package com.attraction.utils;

import com.attraction.constants.UserPasswordConstant;
import com.attraction.enums.PasswordStrength;

public class PasswordValidatorUtil {

    /**
     * 检测密码强度
     *
     * @param password 原始密码
     * @return 密码强度枚举
     */
    public static Object checkPasswordStrength(String password) {
        // 判空保护，防止空指针
        if (password == null || password.isBlank()) {
            return PasswordStrength.WEAK;
        }
        int length = password.length();
        // 长度不在合法区间直接判定弱密码
        if (length < UserPasswordConstant.PASSWORD_MIN_LENGTH || length > UserPasswordConstant.PASSWORD_MAX_LENGTH) {
            return PasswordStrength.WEAK;
        }

        int matchCount = 0;
        // find()：查找字符串中是否包含该类型字符（重点，替换原来错误的matches()）
        if (UserPasswordConstant.DIGIT_PATTERN.matcher(password).find()) {
            matchCount++;
        }
        if (UserPasswordConstant.LOWERCASE_PATTERN.matcher(password).find()) {
            matchCount++;
        }
        if (UserPasswordConstant.UPPERCASE_PATTERN.matcher(password).find()) {
            matchCount++;
        }
        if (UserPasswordConstant.SPECIAL_CHAR_PATTERN.matcher(password).find()) {
            matchCount++;
        }

        if (matchCount >= UserPasswordConstant.STRONG_PASSWORD) {
            return PasswordStrength.STRONG;
        } else if (matchCount == UserPasswordConstant.MEDIUM_PASSWORD) {
            return PasswordStrength.MEDIUM;
        } else {
            return PasswordStrength.WEAK;
        }
    }
}

