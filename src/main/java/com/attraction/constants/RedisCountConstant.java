package com.attraction.constants;

/**
 * Redis key 前缀与有效期常量。
 * 约定：所有 key 前缀都以 ":" 结尾，调用处直接拼接，不要再手动加 ":"。
 */
public class RedisCountConstant {

    /* ==================== 用户 ==================== */
    /** 登录 token，key = USER_TOKEN + 手机号 */
    public static final String USER_TOKEN = "user:token:";
    /** 用户信息缓存，key = USER_MESSAGE + 用户ID */
    public static final String USER_MESSAGE = "user:message:";
    /** 登录失败次数，key = LOGIN_FAIL_COUNT + 用户名 */
    public static final String LOGIN_FAIL_COUNT = "login:fail:";

    /* ==================== 验证码 ==================== */
    /** 短信验证码，key = LOGIN_CODE + 手机号 */
    public static final String LOGIN_CODE = "sms:code:";
    /** 同手机号发送间隔，key = SMS_LIMIT + 手机号 */
    public static final String SMS_LIMIT = "sms:limit:";
    /** 短信接口 IP 限流，key = SMS_IP_LIMIT + ip */
    public static final String SMS_IP_LIMIT = "sms:login:ip:";

    /* ==================== 音乐任务 ==================== */
    public static final String MUSIC_TASK_SUBMIT = "music:task:submit:";

    /* ==================== 有效期（名字带单位） ==================== */
    /** token 有效期：小时 */
    public static final long TOKEN_TTL_HOURS = 2L;
    /** 验证码有效期：秒 */
    public static final long CODE_TTL_SECONDS = 300L;
    /** 同手机号两次发送验证码的最小间隔：秒 */
    public static final long SMS_INTERVAL_SECONDS = 60L;
    /** 用户信息缓存：分钟 */
    public static final long USER_TTL_MINUTES = 180L;
    /** 音乐任务提交去重：秒 */
    public static final long MUSIC_TASK_SUBMIT_TTL_SECONDS = 120L;
    /** 短信 IP 限流统计周期：秒 */
    public static final long SMS_IP_PERIOD_SECONDS = 60;
    /** 同一个 IP 每周期最多请求次数 */
    public static final int SMS_IP_MAX_COUNT = 5;

    /* ==================== Lua 脚本返回状态 ==================== */
    /** 0：允许发送新验证码 */
    public static final int SMS_LUA_CAN_SEND_NEW = 0;
    /** 1：存在未过期旧验证码，直接返回 */
    public static final int SMS_LUA_HAS_OLD_CODE = 1;
    /** 2：发送频繁，限流拦截 */
    public static final int SMS_LUA_FREQUENT_LIMIT = 2;

    /* ==================== key 构造（推荐直接用） ==================== */
    public static String userToken(String phone) {
        return USER_TOKEN + phone;
    }

    public static String loginCode(String phone) {
        return LOGIN_CODE + phone;
    }

    public static String loginFailCount(String username) {
        return LOGIN_FAIL_COUNT + username;
    }
}