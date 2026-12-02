package com.attraction.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * AI 景点推荐配置，对应 application-dev / application-pro.properties 里的 ai.*。
 * apiKey 只从配置读取，任何日志都不允许打印。
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "ai")
public class AiProperties {

    /** 总开关：关闭时推荐直接降级为数据库候选景点 */
    private boolean enabled = true;

    /** 华为云 MaaS 对话接口地址，如 https://api.modelarts-maas.com/v2/chat/completions */
    private String baseUrl;

    /** MaaS API Key，调用时以 Authorization: Bearer {apiKey} 传递 */
    private String apiKey;

    /** 模型名称，如 glm-5.3 */
    private String model;

    /** 连接与读取超时（秒） */
    private int timeoutSeconds = 30;

    /** 采样温度 */
    private double temperature = 0.7;

    /** 单次回复最大 token 数 */
    private int maxTokens = 1500;

    /** 流式（SSE）响应连接超时（秒），长连接建议给大一点 */
    private int streamTimeoutSeconds = 300;
}