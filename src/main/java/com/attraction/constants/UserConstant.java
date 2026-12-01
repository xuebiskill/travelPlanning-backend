package com.attraction.constants;

/**
 * 用户模块文案：账号、密码、手机号、验证码、登录状态。
 * 从 MessageConstant 抽离，名字与取值保持原样，避免已引用处改动。
 */
public class UserConstant {

    /* ---------- 账号 ---------- */
    public static final String ACCOUT_REPEAT = "用户名重复";
    public static final String ACCOUT_ERROR = "账号长度不可以，请重新进行输入";
    public static final String ACCOUT_NOEXIST = "账号不存在";
    public static final String USERNAME_NULL = "用户名为空";
    public static final String USER_NOT_FOUND = "用户不存在";
    public static final String USER_ID_NULL = "userId不能为空";

    /* ---------- 密码 ---------- */
    public static final String PASSWORD_NULL = "密码为空";
    public static final String PASSWORD_CONFIRM_NOT_MATCH = "两次输入密码不一致";
    public static final String PASSWORD_WEAK = "密码过弱";
    public static final String UPDATE_OKAY = "修改成功，请进行登录吧";

    /* ---------- 手机号 ---------- */
    public static final String PHONE_NULL = "手机号输入为空";
    public static final String PHONE_ERROR = "手机号不合法，请重新输入";
    public static final String PHONE_EXIST = "手机号已存在请换一个试试吧";
    public static final String PHONE_NONEEXIST = "手机号不存在";

    /* ---------- 验证码 ---------- */
    public static final String CODE_NONEEXIST = "验证码不存在";
    public static final String CODE_ERROR = "验证码错误";
    public static final String CODE_FREECUENT = "验证码请求过于频繁";
    public static final String CODE_VERIFY_FAIL = "验证码校验失败";
    public static final String SMS_IP_TOO_MANY = "当前IP请求过于频繁，请稍后再试";

    /* ---------- 登录与状态 ---------- */
    public static final String LOGIN_FAIL = "账号、密码、手机号不匹配，登录失败";
    public static final String LOGIN_EXPIRED = "登录状态已失效";
    public static final String LOGIN_DEVICE_ERROR = "登录设备类型不合法";
    public static final String USER_FROZEN = "账号已被冻结，请联系管理员处理";
    public static final String USER_STATE_ABNORMAL = "用户已被封禁";

    public static final String UNKNOW_ERROR="未知错误";

    public static final String CAPTCHA_ERROR="验证码图片生成失败";

}