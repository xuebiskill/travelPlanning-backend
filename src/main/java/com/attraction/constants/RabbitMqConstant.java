package com.attraction.constants;

/**
 * RabbitMQ 交换机、队列与路由键常量。
 * 命名统一使用小写点分风格，便于在管理台按业务模块区分。
 */
public final class RabbitMqConstant {

    /** 业务主题交换机，按 routing key 前缀路由消息 */
    public static final String EXCHANGE = "attraction.topic.exchange";

    /** 景点/旅行清单通知队列 */
    public static final String NOTICE_QUEUE = "attraction.notice.queue";

    /** 通知队列绑定键，匹配 attraction.notice 下的所有事件 */
    public static final String NOTICE_ROUTING_KEY = "attraction.notice.#";

    /** 死信交换机，消费失败且不再重试的消息转存到这里 */
    public static final String DEAD_LETTER_EXCHANGE = "attraction.dead.letter.exchange";

    /** 死信队列，便于排查与人工补偿 */
    public static final String DEAD_LETTER_QUEUE = "attraction.notice.dead.queue";

    /** 死信路由键 */
    public static final String DEAD_LETTER_ROUTING_KEY = "attraction.notice.dead";

    /** 消息体允许反序列化的包前缀 */
    public static final String TRUSTED_PACKAGE = "com.attraction.*";

    private RabbitMqConstant() {
    }
}