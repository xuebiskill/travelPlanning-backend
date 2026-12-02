package com.attraction.service.impl;

import com.attraction.constants.AiConstant;
import com.attraction.dto.AiChatDto;
import com.attraction.dto.AiChatStreamDto;
import com.attraction.entity.Attraction;
import com.attraction.entity.Destination;
import com.attraction.exception.BizException;
import com.attraction.mapper.AttractionMapper;
import com.attraction.mapper.DestinationMapper;
import com.attraction.properties.AiProperties;
import com.attraction.service.AiChatService;
import com.attraction.service.OssService;
import com.attraction.utils.AiClient;
import com.attraction.utils.SnowflakeUtil;
import com.attraction.vo.AiChatReplyVo;
import com.attraction.vo.AttractionOptionVo;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * AI 景点推荐业务实现。
 * 核心：景点由大模型根据用户的“想去的地方”生成（不局限于库里已有数据），
 * 生成后按「目的地名 + 景点名」去重落库，再以带真实 id 的选项返回，供加入旅游清单。
 * AI 不可用时降级为数据库里的候选景点。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatServiceImpl implements AiChatService {

    private final DestinationMapper destinationMapper;
    private final AttractionMapper attractionMapper;
    private final AiClient aiClient;
    private final AiProperties aiProperties;
    private final PlatformTransactionManager transactionManager;
    private final OssService ossService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ExecutorService streamExecutor = Executors.newCachedThreadPool(runnable -> {
        Thread thread = new Thread(runnable, "ai-sse-");
        thread.setDaemon(true);
        return thread;
    });

    /* ==================== 非流式：AI 生成景点 ==================== */

    @Override
    public AiChatReplyVo recommendAttractions(AiChatDto dto) {
        try {
            GeneratedResult result = generateAttractions(
                    dto.getDestinationId(), dto.getDestinationName(), dto.getMessage());
            return new AiChatReplyVo(result.reply, result.options);
        } catch (BizException e) {
            /* AI 不可用时降级到库里该目的地的已有景点 */
            List<Attraction> candidates = loadDbCandidates(dto.getDestinationId(), dto.getDestinationName());
            if (!candidates.isEmpty()) {
                log.warn("AI 生成景点失败，降级为数据库候选：{}", e.getMessage());
                return fallbackReply(candidates);
            }
            throw e;
        }
    }

    /* ==================== 流式：SSE 对话 ==================== */

    @Override
    public SseEmitter streamChat(AiChatStreamDto dto) {
        long timeoutMillis = Math.max(1, aiProperties.getStreamTimeoutSeconds()) * 1000L;
        SseEmitter emitter = new SseEmitter(timeoutMillis);
        streamExecutor.execute(() -> doStreamChat(dto, emitter));
        return emitter;
    }

    private void doStreamChat(AiChatStreamDto dto, SseEmitter emitter) {
        boolean textStreamed = false;
        try {
            String destinationName = resolveDestinationName(dto.getDestinationId(), dto.getDestinationName());
            aiClient.streamChat(
                    buildStreamSystemPrompt(),
                    buildStreamUserPrompt(destinationName, dto.getMessage()),
                    delta -> {
                        try {
                            sendEvent(emitter, "message", Map.of("content", delta));
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    });
            textStreamed = true;
            /* 文字流完之后，再让模型产出结构化景点并落库，供前端勾选 */
            GeneratedResult result = generateAttractions(
                    dto.getDestinationId(), dto.getDestinationName(), dto.getMessage());
            sendEvent(emitter, "attractions", Map.of("attractions", result.options));
            sendEvent(emitter, "done", Map.of("done", true));
            emitter.complete();
        } catch (Exception e) {
            log.warn("AI 流式对话失败，尝试降级：{}", e.getMessage());
            try {
                List<Attraction> candidates = loadDbCandidates(dto.getDestinationId(), dto.getDestinationName());
                if (!candidates.isEmpty()) {
                    if (!textStreamed) {
                        sendEvent(emitter, "message", Map.of("content", AiConstant.AI_DEFAULT_REPLY));
                    }
                    sendAttractionsEvent(emitter, candidates);
                    sendEvent(emitter, "done", Map.of("done", true));
                    emitter.complete();
                } else {
                    String msg = e instanceof BizException ? e.getMessage() : AiConstant.AI_CALL_FAILED;
                    sendEvent(emitter, "error", Map.of("message", msg));
                    emitter.complete();
                }
            } catch (Exception ex) {
                emitter.completeWithError(ex);
            }
        }
    }

    /* ==================== 核心：AI 生成景点 + 落库 ==================== */

    /**
     * 调模型生成目的地景点，并按「目的地名 + 景点名」去重写入数据库，返回带真实 id 的选项。
     *
     * @param destinationId   目的地ID，可空
     * @param destinationName 目的地名称，可空
     * @param message         用户需求
     * @return 生成结果（回复语 + 已落库景点选项）
     */
    private GeneratedResult generateAttractions(Long destinationId, String destinationName, String message) {
        Destination existing = null;
        String targetName = null;
        if (destinationId != null) {
            existing = destinationMapper.selectById(destinationId);
            if (existing == null) {
                throw new BizException(AiConstant.DESTINATION_NOT_FOUND);
            }
            targetName = existing.getName();
        } else if (destinationName != null && !destinationName.isBlank()) {
            targetName = destinationName.trim();
            existing = destinationMapper.selectByName(targetName);
        } else {
            throw new BizException(AiConstant.DESTINATION_REQUIRED);
        }

        String content = aiClient.chat(buildGenerateSystemPrompt(), buildGenerateUserPrompt(targetName, message));
        JsonNode root;
        try {
            root = objectMapper.readTree(stripCodeFence(content));
        } catch (Exception e) {
            throw new BizException(AiConstant.AI_CALL_FAILED);
        }
        JsonNode destNode = root.path("destination");
        JsonNode array = root.isArray() ? root : root.path("attractions");
        String reply = root.isArray()
                ? AiConstant.AI_DEFAULT_REPLY
                : textOrDefault(root.path("reply"), AiConstant.AI_DEFAULT_REPLY);

        List<AttractionDraft> drafts = parseDrafts(array);
        if (drafts.isEmpty()) {
            throw new BizException(AiConstant.AI_ATTRACTION_EMPTY);
        }

        String finalName = targetName;
        if ((finalName == null || finalName.isBlank()) && destNode != null) {
            finalName = textOrNull(destNode.path("name"));
        }
        if (finalName == null || finalName.isBlank()) {
            throw new BizException(AiConstant.DESTINATION_REQUIRED);
        }

        final Destination existingFinal = existing;
        final String finalNameFinal = finalName;
        final JsonNode destNodeFinal = destNode;
        final String replyFinal = reply;
        TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
        GeneratedResult result = transactionTemplate.execute(status -> {
            Destination destination = existingFinal;
            if (destination == null) {
                destination = buildDestination(finalNameFinal, destNodeFinal);
                destinationMapper.insert(destination);
            }
            int baseSort = attractionMapper.countByDestination(destination.getId());
            int index = 0;
            List<AttractionOptionVo> options = new ArrayList<>();
            for (AttractionDraft draft : drafts) {
                Attraction attraction = attractionMapper.selectByDestinationAndName(destination.getId(), draft.name);
                if (attraction == null) {
                    attraction = buildAttraction(destination.getId(), draft, baseSort + index++);
                    try {
                        attractionMapper.insert(attraction);
                    } catch (DuplicateKeyException ex) {
                        attraction = attractionMapper.selectByDestinationAndName(destination.getId(), draft.name);
                        if (attraction == null) {
                            continue;
                        }
                    }
                }
                options.add(toOption(attraction, draft.reason));
            }
            return new GeneratedResult(replyFinal, options);
        });
        return result == null ? new GeneratedResult(replyFinal, List.of()) : result;
    }

    /** 解析模型返回的景点数组 */
    private List<AttractionDraft> parseDrafts(JsonNode array) {
        List<AttractionDraft> drafts = new ArrayList<>();
        if (array == null || !array.isArray()) {
            return drafts;
        }
        for (JsonNode node : array) {
            String name = textOrNull(node.path("name"));
            if (name == null) {
                continue;
            }
            AttractionDraft draft = new AttractionDraft();
            draft.name = name;
            draft.description = textOrNull(node.path("description"));
            draft.address = textOrNull(node.path("address"));
            draft.category = textOrNull(node.path("category"));
            draft.ticketPrice = parseDecimal(node.path("ticketPrice"));
            draft.openTime = textOrNull(node.path("openTime"));
            draft.tags = textOrNull(node.path("tags"));
            draft.longitude = parseDecimal(node.path("longitude"));
            draft.latitude = parseDecimal(node.path("latitude"));
            draft.reason = textOrDefault(node.path("reason"),
                    draft.description == null ? "值得一去" : draft.description);
            drafts.add(draft);
        }
        return drafts;
    }

    /** AI 生成景点时若目的地不在库中，则建档 */
    private Destination buildDestination(String name, JsonNode destNode) {
        LocalDateTime now = LocalDateTime.now();
        Destination destination = new Destination();
        destination.setId(SnowflakeUtil.nextId());
        destination.setName(name);
        destination.setCountry("中国");
        if (destNode != null && !destNode.isMissingNode()) {
            destination.setProvince(textOrNull(destNode.path("province")));
            destination.setCity(textOrNull(destNode.path("city")));
            destination.setSummary(textOrNull(destNode.path("summary")));
        }
        destination.setCoverImage(ossService.buildDestinationCoverUrl(name));
        destination.setHot(0);
        destination.setState("ENABLED");
        destination.setSort(0);
        destination.setDeleted(0);
        destination.setCreateTime(now);
        destination.setUpdateTime(now);
        return destination;
    }

    /** 把 AI 生成的景点转实体（落库用） */
    private Attraction buildAttraction(Long destinationId, AttractionDraft draft, int sort) {
        LocalDateTime now = LocalDateTime.now();
        Attraction attraction = new Attraction();
        attraction.setId(SnowflakeUtil.nextId());
        attraction.setDestinationId(destinationId);
        attraction.setName(draft.name);
        attraction.setDescription(draft.description);
        attraction.setAddress(draft.address);
        attraction.setCategory(draft.category);
        attraction.setTicketPrice(draft.ticketPrice);
        attraction.setOpenTime(draft.openTime);
        attraction.setCoverImage(null);
        attraction.setRating(null);
        attraction.setTags(draft.tags);
        attraction.setLongitude(draft.longitude);
        attraction.setLatitude(draft.latitude);
        attraction.setSort(sort);
        attraction.setState("ENABLED");
        attraction.setDeleted(0);
        attraction.setCreateTime(now);
        attraction.setUpdateTime(now);
        return attraction;
    }

    /* ==================== 提示词 ==================== */

    private String buildGenerateSystemPrompt() {
        return "你是资深旅游规划师。请根据用户想去的城市或地区与其需求，推荐 3 到 8 个真实存在的景点。"
                + "只返回一个 JSON 对象，格式为："
                + "{\"destination\":{\"name\":\"城市名\",\"province\":\"省份\",\"city\":\"城市\",\"summary\":\"一句话介绍\"},"
                + "\"reply\":\"一句总体推荐语\","
                + "\"attractions\":[{\"name\":\"景点名\",\"description\":\"简介\",\"address\":\"地址\","
                + "\"category\":\"人文/自然/美食/亲子/休闲\",\"ticketPrice\":60,\"openTime\":\"08:30-17:00\","
                + "\"tags\":\"历史,建筑\",\"longitude\":116.397,\"latitude\":39.918,\"reason\":\"推荐理由\"}]}。"
                + "要求：景点必须真实存在；ticketPrice、longitude、latitude 用数字（经纬度 WGS84 或 GCJ02 均可，免费票价填 0）；"
                + "不要输出 JSON 以外的任何内容，不要 Markdown 代码块。";
    }

    private String buildGenerateUserPrompt(String targetName, String message) {
        String place = (targetName == null || targetName.isBlank())
                ? "请根据用户需求判断用户想去的城市或地区"
                : "用户想去的城市或地区：" + targetName;
        return place + "\n用户需求：" + (message == null || message.isBlank() ? "推荐经典必去景点" : message.trim());
    }

    private String buildStreamSystemPrompt() {
        return "你是专业、热情的旅游规划助手，用简洁自然的中文回答用户的旅行问题。"
                + "回答控制在300字以内，条理清晰，可以介绍当地值得去的景点。";
    }

    private String buildStreamUserPrompt(String destinationName, String message) {
        StringBuilder builder = new StringBuilder();
        if (destinationName != null && !destinationName.isBlank()) {
            builder.append("目的地：").append(destinationName).append('\n');
        }
        builder.append("用户问题：")
                .append(message == null || message.isBlank() ? "请推荐值得去的景点" : message.trim())
                .append('\n');
        return builder.toString();
    }

    /* ==================== 降级与工具 ==================== */

    /** 解析目的地名称：优先用 id 查名字，其次用请求里的名称 */
    private String resolveDestinationName(Long destinationId, String destinationName) {
        if (destinationId != null) {
            Destination destination = destinationMapper.selectById(destinationId);
            return destination == null ? null : destination.getName();
        }
        return (destinationName == null || destinationName.isBlank()) ? null : destinationName.trim();
    }

    /** 降级用：查库里该目的地的已有景点 */
    private List<Attraction> loadDbCandidates(Long destinationId, String destinationName) {
        Destination destination = null;
        if (destinationId != null) {
            destination = destinationMapper.selectById(destinationId);
        } else if (destinationName != null && !destinationName.isBlank()) {
            destination = destinationMapper.selectByName(destinationName.trim());
        }
        if (destination == null) {
            return List.of();
        }
        List<Attraction> all = attractionMapper.selectByDestinationId(destination.getId());
        return all == null ? List.of() : all;
    }

    /** 降级：候选景点全部返回 */
    private AiChatReplyVo fallbackReply(List<Attraction> candidates) {
        List<AttractionOptionVo> options = new ArrayList<>();
        for (Attraction attraction : candidates) {
            options.add(toOption(attraction, defaultReason(attraction)));
        }
        return new AiChatReplyVo(AiConstant.AI_DEFAULT_REPLY, options);
    }

    /** 以 SSE 发送可勾选景点事件（降级用） */
    private void sendAttractionsEvent(SseEmitter emitter, List<Attraction> candidates) throws IOException {
        List<AttractionOptionVo> options = new ArrayList<>();
        for (Attraction attraction : candidates) {
            options.add(toOption(attraction, defaultReason(attraction)));
        }
        sendEvent(emitter, "attractions", Map.of("attractions", options));
    }

    /** SSE 统一发送：String 原样发送，其余先序列化成 JSON */
    private void sendEvent(SseEmitter emitter, String eventName, Object payload) throws IOException {
        String json = payload instanceof String text ? text : objectMapper.writeValueAsString(payload);
        emitter.send(SseEmitter.event().name(eventName).data(json));
    }

    /** 实体转景点选项 */
    private AttractionOptionVo toOption(Attraction attraction, String reason) {
        AttractionOptionVo vo = new AttractionOptionVo();
        vo.setId(attraction.getId());
        vo.setDestinationId(attraction.getDestinationId());
        vo.setName(attraction.getName());
        vo.setDescription(attraction.getDescription());
        vo.setAddress(attraction.getAddress());
        vo.setCategory(attraction.getCategory());
        vo.setTicketPrice(attraction.getTicketPrice());
        vo.setOpenTime(attraction.getOpenTime());
        vo.setCoverImage(attraction.getCoverImage());
        vo.setRating(attraction.getRating());
        vo.setTags(attraction.getTags());
        vo.setLongitude(attraction.getLongitude());
        vo.setLatitude(attraction.getLatitude());
        vo.setReason(reason);
        return vo;
    }

    /** 去掉模型可能带上的 ```json 代码块 */
    private String stripCodeFence(String content) {
        String text = content == null ? "" : content.trim();
        if (text.startsWith("```")) {
            int firstLineBreak = text.indexOf('\n');
            if (firstLineBreak > -1) {
                text = text.substring(firstLineBreak + 1);
            }
            if (text.endsWith("```")) {
                text = text.substring(0, text.length() - 3);
            }
        }
        return text.trim();
    }

    private BigDecimal parseDecimal(JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return null;
        }
        try {
            if (node.isNumber()) {
                return node.decimalValue();
            }
            String text = node.asText("").replace("元", "").trim();
            return text.isEmpty() ? null : new BigDecimal(text);
        } catch (Exception e) {
            return null;
        }
    }

    private String defaultReason(Attraction attraction) {
        if (attraction.getDescription() != null && !attraction.getDescription().isBlank()) {
            return attraction.getDescription();
        }
        return attraction.getCategory() == null ? "值得一去" : "值得一去的" + attraction.getCategory() + "景点";
    }

    private String textOrDefault(JsonNode node, String defaultValue) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return defaultValue;
        }
        String text = node.asText("");
        return text.isBlank() ? defaultValue : text.trim();
    }

    private String textOrNull(JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return null;
        }
        String text = node.asText("");
        return text.isBlank() ? null : text.trim();
    }

    /** 生成结果：回复语 + 已落库景点选项 */
    private static class GeneratedResult {
        private final String reply;
        private final List<AttractionOptionVo> options;

        private GeneratedResult(String reply, List<AttractionOptionVo> options) {
            this.reply = reply;
            this.options = options;
        }
    }

    /** AI 生成的单个景点草稿 */
    private static class AttractionDraft {
        private String name;
        private String description;
        private String address;
        private String category;
        private BigDecimal ticketPrice;
        private String openTime;
        private String tags;
        private BigDecimal longitude;
        private BigDecimal latitude;
        private String reason;
    }
}