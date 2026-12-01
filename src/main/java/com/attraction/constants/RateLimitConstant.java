package com.attraction.constants;

public class RateLimitConstant {

    /* ---------- 提示文案 ---------- */
    public static final String TOO_MANY = "请求过于频繁，请稍后再试";
    public static final String NO_DEVICE = "缺少设备标识";
    public static final String BANNED = "访问已被临时封禁";

    /* ---------- Redis key 前缀 ---------- */
    public static final String KEY_API_IP = "rate:api:ip:";
    public static final String KEY_LOGIN_IP = "rate:login:ip:";
    public static final String KEY_LOGIN_DEV = "rate:login:dev:";
    public static final String KEY_SMS_IP = "rate:sms:ip:";
    public static final String KEY_SMS_DEV = "rate:sms:dev:";
    public static final String KEY_BAN_IP = "ban:ip:";

    /* ---------- 请求头 ---------- */
    public static final String HEADER_DEVICE_ID = "X-Device-Id";
    public static final String HEADER_LIMIT = "X-RateLimit-Limit";
    public static final String HEADER_REMAINING = "X-RateLimit-Remaining";
    public static final String HEADER_RETRY_AFTER = "Retry-After";

    /* ---------- 接口路径 ---------- */
    public static final String PATH_LOGIN = "/user/login";
    public static final String PATH_SMS = "/user/sms";
}