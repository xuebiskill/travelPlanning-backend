package com.attraction.aop;

import com.attraction.annotation.AuditLog;
import com.attraction.dto.AuditLogDto;
import com.attraction.dto.UserLoginDto;
import com.attraction.entity.User;
import com.attraction.mapper.UserMapper;
import com.attraction.service.AuditLogService;
import com.attraction.vo.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Slf4j
@Aspect
@Component
@Order(2)
public class AuditLogAspect {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final Set<String> SENSITIVE_NAMES = Set.of(
            "password", "pwd", "token", "phone", "code",
            "authorization", "secret", "oldpassword",
            "newpassword", "confirmpassword"
    );

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private UserMapper userMapper;

    @Around("@annotation(auditLog)")
    public Object around(ProceedingJoinPoint joinPoint, AuditLog auditLog) throws Throwable {
        long start = System.currentTimeMillis();
        String ip = "-";
        String uri = "-";
        Long userId = null;

        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            ip = request.getRemoteAddr();
            uri = request.getRequestURI();

            Object rawUserId = request.getAttribute("userId");
            if (rawUserId instanceof Number) {
                userId = ((Number) rawUserId).longValue();
            }
        }

        boolean success = true;
        Integer code = null;

        try {
            Object result = joinPoint.proceed();
            if (result instanceof Result<?> r) {
                code = r.getCode();
            }
            return result;
        } catch (Throwable e) {
            success = false;
            throw e;
        } finally {
            /*
             * 审计是旁路逻辑，绝对不能影响业务请求。
             * 之前 resolveUsername() 会查一次数据库，数据库一挂，
             * 这个 finally 抛异常会直接顶掉正常返回值，接口就变成 500 "未知错误"。
             */
            try {
                long cost = System.currentTimeMillis() - start;
                String username = resolveUsername(userId, joinPoint.getArgs());
                String params = buildParams(joinPoint);

                log.info("[AUDIT] trace={} user={} username={} ip={} module={} action={} method={} code={} success={} cost={}ms",
                        MDC.get("traceId"), userId, username, ip, auditLog.module(),
                        auditLog.action(), joinPoint.getSignature().toShortString(),
                        code, success, cost);

                AuditLogDto dto = new AuditLogDto();
                dto.setTraceId(MDC.get("traceId"));
                dto.setUserId(userId);
                dto.setUsername(truncate(username, 50));
                dto.setModule(auditLog.module());
                dto.setAction(auditLog.action());
                dto.setMethod(joinPoint.getSignature().toShortString());
                dto.setUri(uri);
                dto.setIp(ip);
                dto.setParams(params);
                dto.setResultCode(code);
                dto.setSuccess(success);
                dto.setCost(cost);
                auditLogService.save(dto);
            } catch (Throwable auditError) {
                log.warn("[AUDIT] 审计写入失败（不影响业务）：{}", auditError.getMessage());
            }
        }
    }

    private String resolveUsername(Long userId, Object[] args) {
        /* 拦截器解析 token 后放进 request 的 username，优先用，省掉一次查库 */
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            Object attr = attributes.getRequest().getAttribute("username");
            if (attr instanceof String name && !name.isBlank()) {
                return name;
            }
        }

        if (userId != null) {
            User user = userMapper.selectById(userId);
            if (user != null) {
                return user.getUsername();
            }
        }

        for (Object arg : args) {
            if (arg instanceof UserLoginDto dto) {
                return dto.getUsername();
            }
        }

        return null;
    }

    private String buildParams(ProceedingJoinPoint joinPoint) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            String[] names = signature.getParameterNames();
            Object[] args = joinPoint.getArgs();
            Map<String, Object> values = new LinkedHashMap<>();

            for (int i = 0; i < args.length; i++) {
                String name = names != null && i < names.length ? names[i] : "arg" + i;
                if (isSensitive(name)) {
                    continue;
                }

                Object value = args[i];
                if (value == null
                        || value instanceof ServletRequest
                        || value instanceof ServletResponse
                        || value instanceof MultipartFile) {
                    continue;
                }

                if (value instanceof CharSequence
                        || value instanceof Number
                        || value instanceof Boolean
                        || value instanceof Character
                        || value.getClass().isEnum()) {
                    values.put(name, truncate(String.valueOf(value), 200));
                }
            }

            if (values.isEmpty()) {
                return null;
            }

            return truncate(OBJECT_MAPPER.writeValueAsString(values), 2000);
        } catch (Exception e) {
            log.warn("审计参数序列化失败：{}", e.getMessage());
            return null;
        }
    }

    private boolean isSensitive(String name) {
        String value = name == null ? "" : name.toLowerCase();
        return SENSITIVE_NAMES.stream().anyMatch(value::contains);
    }

    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }
}
