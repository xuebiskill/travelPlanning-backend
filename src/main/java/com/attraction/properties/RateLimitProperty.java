package com.attraction.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 限流配置，对应 application-dev.properties 里的 rate-limit.*
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "rate-limit")
public class RateLimitProperty {
    /** 总开关 */
    private boolean enabled;
    /** 普通接口：同一 IP 在 apiWindow 秒内允许的请求数 */
    private long apiLimit;
    /** 普通接口窗口长度（秒） */
    private long apiWindow;
    /** 登录接口：同一 IP 在 loginWindow 秒内允许的请求数 */
    private long loginIpLimit;
    /** 登录接口：同一设备在 loginWindow 秒内允许的请求数 */
    private long loginDeviceLimit;
    /** 登录接口窗口长度（秒） */
    private long loginWindow;
    /** 超限后封禁 IP 的分钟数 */
    private long banMinutes;
}