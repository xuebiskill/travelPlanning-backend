package com.attraction.config;

import com.attraction.constants.WebConstant;
import com.attraction.interceptor.LoginInterceptor;
import com.attraction.properties.WebProperties;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Configuration
@Slf4j
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private LoginInterceptor loginInterceptor;

    @Autowired
    private WebProperties webProperties;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        List<String> exclude = new ArrayList<>(List.of(WebConstant.PUBLIC_PATHS));
        exclude.add(WebConstant.ERROR_PATH);

        if (webProperties.isDocsEnabled()) {
            /* 开发环境：文档路径不校验 token，方便直接打开 swagger */
            exclude.addAll(List.of(WebConstant.DOC_PATHS));
        } else {
            registry.addInterceptor(new DocBlockInterceptor())
                    .addPathPatterns(WebConstant.DOC_PATHS)
                    .order(0);
            log.info("[Security] 接口文档已关闭（app.docs-enabled=false）");
        }

        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(exclude.toArray(new String[0]));
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        List<String> patterns = new ArrayList<>();
        List<String> origins = webProperties.getCorsAllowedOrigins();

        if (origins != null) {
            for (String origin : origins) {
                String value = origin == null ? "" : origin.trim();
                if (!value.isEmpty()) {
                    patterns.add(value);
                }
            }
        }

        if (patterns.isEmpty()) {
            /* 配置被清空时，退回常量里的默认来源 */
            patterns.addAll(WebConstant.defaultAllowedOrigins());
        }

        registry.addMapping("/**")
                /* 只放行白名单来源；配置成 * 时才允许任意来源（仅建议 dev 使用） */
                .allowedOriginPatterns(patterns.toArray(new String[0]))
                .allowedMethods(WebConstant.ALLOWED_METHODS)
                .allowedHeaders("*")
                .exposedHeaders(WebConstant.EXPOSED_HEADERS)
                .allowCredentials(false)
                .maxAge(3600);

        log.info("[Security] CORS 允许来源: {}", patterns);
    }

    @Bean
    public JavaTimeModule javaTimeModule() {
        return new JavaTimeModule();
    }

    /**
     * 生产环境拦截接口文档请求，统一返回 404，避免暴露接口与 DTO 结构。
     */
    static class DocBlockInterceptor implements HandlerInterceptor {

        @Override
        public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":0,\"data\":null,\"msg\":\"请求的接口不存在\"}");
            return false;
        }
    }
}
