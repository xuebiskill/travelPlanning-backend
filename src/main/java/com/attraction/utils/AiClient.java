package com.attraction.utils;

import com.attraction.constants.AiConstant;
import com.attraction.exception.BizException;
import com.attraction.properties.AiProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * 华为云 MaaS 大模型调用客户端，支持一次性对话与流式对话（SSE）。
 * 密钥只从 {@link AiProperties} 读取，任何日志都不允许打印。
 */
@Slf4j
@Component
public class AiClient {

    private final AiProperties properties;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestClient restClient;
    private final HttpClient httpClient;

    public AiClient(AiProperties properties) {
        this.properties = properties;
        int timeoutSeconds = Math.max(1, properties.getTimeoutSeconds());
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(timeoutSeconds));
        factory.setReadTimeout(Duration.ofSeconds(timeoutSeconds));
        this.restClient = RestClient.builder().requestFactory(factory).build();
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(timeoutSeconds))
                .build();
    }

    /** 是否已开启且配置了密钥 */
    public boolean isAvailable() {
        return properties.isEnabled()
                && properties.getApiKey() != null
                && !properties.getApiKey().isBlank();
    }

    /**
     * 发起一次单轮对话（非流式）。
     *
     * @param systemPrompt 系统提示词
     * @param userPrompt   用户提示词
     * @return 模型回复的 content 文本
     * @throws BizException 未配置密钥、调用失败或返回为空时抛出
     */
    public String chat(String systemPrompt, String userPrompt) {
        if (!isAvailable()) {
            throw new BizException(AiConstant.AI_CALL_FAILED);
        }
        try {
            String requestJson = objectMapper.writeValueAsString(buildRequestBody(systemPrompt, userPrompt, false));
            /* 用 byte[] 接收，避免响应体交给 Jackson 转换器时因版本差异出问题 */
            byte[] responseBytes = restClient.post()
                    .uri(properties.getBaseUrl())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getApiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestJson)
                    .retrieve()
                    .body(byte[].class);
            if (responseBytes == null || responseBytes.length == 0) {
                throw new BizException(AiConstant.AI_CALL_FAILED);
            }
            JsonNode root = objectMapper.readTree(responseBytes);
            JsonNode content = root.path("choices").path(0).path("message").path("content");
            if (content.isMissingNode() || content.asText().isBlank()) {
                throw new BizException(AiConstant.AI_CALL_FAILED);
            }
            return content.asText();
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用 AI 模型失败：{}", e.getMessage());
            throw new BizException(AiConstant.AI_CALL_FAILED);
        }
    }

    /**
     * 发起一次单轮流式对话（SSE）。每收到一个文本片段就回调 onContent，
     * 收到 [DONE] 或流结束后正常返回；失败抛出 {@link BizException}。
     *
     * @param systemPrompt 系统提示词
     * @param userPrompt   用户提示词
     * @param onContent    文本片段回调
     */
    public void streamChat(String systemPrompt, String userPrompt, Consumer<String> onContent) {
        if (!isAvailable()) {
            throw new BizException(AiConstant.AI_CALL_FAILED);
        }
        try {
            String requestJson = objectMapper.writeValueAsString(buildRequestBody(systemPrompt, userPrompt, true));
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(properties.getBaseUrl()))
                    .timeout(Duration.ofSeconds(Math.max(1, properties.getTimeoutSeconds())))
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getApiKey())
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .header(HttpHeaders.ACCEPT, MediaType.TEXT_EVENT_STREAM_VALUE)
                    .POST(HttpRequest.BodyPublishers.ofString(requestJson, StandardCharsets.UTF_8))
                    .build();
            HttpResponse<Stream<String>> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofLines());
            if (response.statusCode() != 200) {
                log.error("AI 流式接口返回非 200：{}", response.statusCode());
                throw new BizException(AiConstant.AI_CALL_FAILED);
            }
            try (Stream<String> lines = response.body()) {
                Iterator<String> iterator = lines.iterator();
                while (iterator.hasNext()) {
                    String data = extractData(iterator.next());
                    if (data == null) {
                        continue;
                    }
                    if ("[DONE]".equals(data)) {
                        break;
                    }
                    String content = extractDeltaContent(data);
                    if (content != null && !content.isEmpty()) {
                        onContent.accept(content);
                    }
                }
            }
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用 AI 流式接口失败：{}", e.getMessage());
            throw new BizException(AiConstant.AI_CALL_FAILED);
        }
    }

    /** 组装请求体，stream 决定是否流式 */
    private Map<String, Object> buildRequestBody(String systemPrompt, String userPrompt, boolean stream) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", properties.getModel());
        body.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userPrompt)));
        body.put("temperature", properties.getTemperature());
        body.put("max_tokens", properties.getMaxTokens());
        body.put("stream", stream);
        return body;
    }

    /** 取出 SSE 一行的 data 内容，兼容带/不带 data: 前缀与注释行 */
    private String extractData(String line) {
        if (line == null) {
            return null;
        }
        String trimmed = line.trim();
        if (trimmed.isEmpty() || trimmed.startsWith(":")) {
            return null;
        }
        if (trimmed.startsWith("data:")) {
            String data = trimmed.substring("data:".length()).trim();
            return data.isEmpty() ? null : data;
        }
        if (trimmed.startsWith("{")) {
            return trimmed;
        }
        return null;
    }

    /** 从流式 chunk 里取 choices[0].delta.content */
    private String extractDeltaContent(String data) {
        try {
            JsonNode root = objectMapper.readTree(data);
            JsonNode delta = root.path("choices").path(0).path("delta").path("content");
            return delta.isMissingNode() || delta.isNull() ? null : delta.asText("");
        } catch (Exception e) {
            return null;
        }
    }
}