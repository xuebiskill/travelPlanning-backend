package com.attraction.filter;

import com.attraction.constants.RateLimitConstant;
import com.attraction.properties.RateLimitProperty;
import com.attraction.utils.IpUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.List;

/**
 * 接口限流过滤器。
 *
 * 普通接口：按 IP 限流。
 * 登录/短信接口：按 IP 用更严的额度限流，超限临时封禁该 IP。
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class RateLimitFilter extends OncePerRequestFilter {

    @Autowired
    private StringRedisTemplate redis;

    @Autowired
    private RateLimitProperty props;

    /** INCR 计数，第一次设置过期时间，脚本见 resources/lua/rate_limit.lua */
    private static final DefaultRedisScript<Long> SCRIPT;

    static {
        SCRIPT = new DefaultRedisScript<>();
        SCRIPT.setLocation(new ClassPathResource("lua/rate_limit.lua"));
        SCRIPT.setResultType(Long.class);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!props.isEnabled() || "OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String uri = request.getRequestURI();
        return uri.startsWith("/ws/") || uri.startsWith("/swagger") || uri.startsWith("/v3/api-docs") || uri.equals("/error");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        String path = request.getRequestURI();
        String ip = IpUtil.getClientIp(request);

        // 0. 已被封禁的 IP 直接拒绝
        if (isBanned(ip)) {
            write(response, 403, RateLimitConstant.BANNED);
            return;
        }

        boolean login = RateLimitConstant.PATH_LOGIN.equals(path);
        boolean sms = RateLimitConstant.PATH_SMS.equals(path);

        // 1. 普通接口：标准额度
        if (!login && !sms) {
            if (hit(RateLimitConstant.KEY_API_IP + ip, props.getApiLimit(), props.getApiWindow(), response)) {
                return;
            }
            chain.doFilter(request, response);
            return;
        }

        // 2. 登录/短信：更严的额度
        String ipPrefix = login ? RateLimitConstant.KEY_LOGIN_IP : RateLimitConstant.KEY_SMS_IP;
        if (hit(ipPrefix + ip, props.getLoginIpLimit(), props.getLoginWindow(), response)) {
            ban(ip);
            return;
        }

        chain.doFilter(request, response);
    }

    /** 计数 +1，超限写 429 并返回 true */
    private boolean hit(String key, long limit, long window, HttpServletResponse response) throws IOException {
        long current;
        try {
            Long count = redis.execute(SCRIPT, List.of(key), String.valueOf(window));
            current = count == null ? 0 : count;
        } catch (Exception e) {
            log.warn("限流 Redis 异常，本次放行: {}", e.getMessage());
            return false;
        }

        response.setHeader(RateLimitConstant.HEADER_LIMIT, String.valueOf(limit));
        response.setHeader(RateLimitConstant.HEADER_REMAINING, String.valueOf(Math.max(0, limit - current)));

        if (current > limit) {
            response.setHeader(RateLimitConstant.HEADER_RETRY_AFTER, String.valueOf(window));
            write(response, 429, RateLimitConstant.TOO_MANY);
            return true;
        }
        return false;
    }

    private boolean isBanned(String ip) {
        try {
            return Boolean.TRUE.equals(redis.hasKey(RateLimitConstant.KEY_BAN_IP + ip));
        } catch (Exception e) {
            return false;
        }
    }

    private void ban(String ip) {
        try {
            redis.opsForValue().set(RateLimitConstant.KEY_BAN_IP + ip,
                    "1", Duration.ofMinutes(props.getBanMinutes()));
        } catch (Exception e) {
            log.warn("封禁 IP 失败: {}", e.getMessage());
        }
    }

    private void write(HttpServletResponse response, int status, String msg) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().print("{\"code\":" + status + ",\"msg\":\"" + msg + "\"}");
    }
}