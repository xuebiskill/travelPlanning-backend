package com.attraction.config;

import com.attraction.constants.RabbitMqConstant;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 基础设施声明。
 * 连接参数（host/port/账号等）由 application-dev / application-pro.properties
 * 中的 spring.rabbitmq.* 提供，这里只负责交换机、队列、绑定和消息转换器。
 * <p>
 * RabbitAdmin 会自动把此处的 Exchange / Queue / Binding 声明到 Broker 上，
 * 条件是两个配置项保持默认值：spring.rabbitmq.dynamic=true。
 */
@Configuration
public class RabbitMqConfig {

    /**
     * 业务主题交换机，消息按 routing key 前缀路由。
     */
    @Bean
    public TopicExchange attractionExchange() {
        return new TopicExchange(RabbitMqConstant.EXCHANGE, true, false);
    }

    /**
     * 通知队列。消费失败并超过重试次数的消息会转到死信交换机，
     * 避免异常消息反复入队阻塞正常消费。
     */
    @Bean
    public Queue attractionNoticeQueue() {
        return QueueBuilder.durable(RabbitMqConstant.NOTICE_QUEUE)
                .deadLetterExchange(RabbitMqConstant.DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(RabbitMqConstant.DEAD_LETTER_ROUTING_KEY)
                .build();
    }

    /**
     * 死信交换机，只接收被拒绝或过期的消息。
     */
    @Bean
    public DirectExchange attractionDeadLetterExchange() {
        return new DirectExchange(RabbitMqConstant.DEAD_LETTER_EXCHANGE, true, false);
    }

    /**
     * 死信队列，保留失败消息供人工排查和补偿。
     */
    @Bean
    public Queue attractionNoticeDeadLetterQueue() {
        return QueueBuilder.durable(RabbitMqConstant.DEAD_LETTER_QUEUE).build();
    }

    /**
     * 通知队列绑定到业务主题交换机。
     */
    @Bean
    public Binding attractionNoticeBinding(Queue attractionNoticeQueue, TopicExchange attractionExchange) {
        return BindingBuilder.bind(attractionNoticeQueue)
                .to(attractionExchange)
                .with(RabbitMqConstant.NOTICE_ROUTING_KEY);
    }

    /**
     * 死信队列绑定到死信交换机。
     */
    @Bean
    public Binding attractionNoticeDeadLetterBinding(Queue attractionNoticeDeadLetterQueue,
                                                     DirectExchange attractionDeadLetterExchange) {
        return BindingBuilder.bind(attractionNoticeDeadLetterQueue)
                .to(attractionDeadLetterExchange)
                .with(RabbitMqConstant.DEAD_LETTER_ROUTING_KEY);
    }

    /**
     * JSON 消息转换器。Spring Boot 4 默认使用 Jackson 3，消息体按 JSON 传输，
     * 并只允许反序列化 com.attraction 包下的类型，防止反序列化漏洞。
     */
    @Bean
    public MessageConverter rabbitMessageConverter() {
        return new JacksonJsonMessageConverter(RabbitMqConstant.TRUSTED_PACKAGE);
    }
}