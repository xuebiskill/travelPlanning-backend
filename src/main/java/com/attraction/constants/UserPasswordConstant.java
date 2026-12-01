package com.attraction.constants;

import java.util.regex.Pattern;

public class UserPasswordConstant {
    // 包含数字
    public static final Pattern DIGIT_PATTERN = Pattern.compile("[0-9]");
    // 小写字母
    public static final Pattern LOWERCASE_PATTERN = Pattern.compile("[a-z]");
    // 大写字母
    public static final Pattern UPPERCASE_PATTERN = Pattern.compile("[A-Z]");
    // 允许的特殊符号
    public static final Pattern SPECIAL_CHAR_PATTERN = Pattern.compile("[@#$%^&+=]");
    // 强密码：满足至少3类
    public static final int STRONG_PASSWORD = 3;
    // 中等密码：满足2类
    public static final int MEDIUM_PASSWORD = 2;

    // 长度范围
    public static final int PASSWORD_MIN_LENGTH = 6;
    public static final int PASSWORD_MAX_LENGTH = 30;
}
