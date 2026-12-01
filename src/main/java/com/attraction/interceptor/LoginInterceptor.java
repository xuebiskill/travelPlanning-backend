package com.attraction.interceptor;

import com.attraction.utils.JwtUtil;
import com.attraction.utils.ThreadLocalUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;

@Component
@Slf4j
public class LoginInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token=request.getHeader("token");
        try {
            Map<String, Object> map = JwtUtil.parseToken(token);
            String phone = (String) map.get("phone");
            ThreadLocalUtil.set(phone);
            return !map.isEmpty();
        }catch (Exception e){
            response.setStatus(401);
            log.info("拦截生效");
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        ThreadLocalUtil.remove();
    }
}
