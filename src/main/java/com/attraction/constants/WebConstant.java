package com.attraction.constants;

import java.util.Arrays;
import java.util.List;

/**
 * Web 层常量：公开路径、接口文档路径、跨域默认值。
 * 集中维护，避免 WebMvcConfig 与 RateLimitFilter 各写一份字符串。
 */
public class WebConstant {

    /** 完全公开、不需要登录的接口 */
    public static final String[] PUBLIC_PATHS = {
            "/user/register",
            "/user/login",
            "/user/forget",
            "/user/code"
    };

    /** 接口文档相关路径：dev 放行，pro 直接 404 */
    public static final String[] DOC_PATHS = {
            "/v3/api-docs/**",
            "/v3/api-docs.yaml",
            "/swagger-ui/**",
            "/swagger-ui.html"
    };

    /** 默认允许跨域的来源：本地 PC 前端 1029、Android 前端 5173 */
    public static final String DEFAULT_ALLOWED_ORIGINS =
            "http://localhost:1029,http://127.0.0.1:1029,"
                    + "http://localhost:5173,http://127.0.0.1:5173";

    /** 允许的请求方法 */
    public static final String[] ALLOWED_METHODS = {
            "GET", "POST", "PUT", "DELETE", "OPTIONS"
    };

    /** 允许前端读取的响应头 */
    public static final String[] EXPOSED_HEADERS = {
            "token", "X-Trace-Id"
    };

    /** 过滤器需要跳过的路径前缀 */
    public static final String WS_PREFIX = "/ws/";
    public static final String SWAGGER_PREFIX = "/swagger";
    public static final String API_DOCS_PREFIX = "/v3/api-docs";
    public static final String ERROR_PATH = "/error";

    private WebConstant() {
    }

    /** 把逗号分隔的默认来源转成 List，供配置属性默认值使用 */
    public static List<String> defaultAllowedOrigins() {
        return Arrays.stream(DEFAULT_ALLOWED_ORIGINS.split(","))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .toList();
    }
}
