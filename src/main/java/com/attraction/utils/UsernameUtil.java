package com.attraction.utils;

import java.util.List;

public class UsernameUtil {
    private static final List<String> BAN_WORD_LIST = List.of("admin", "root", "system", "test");
    public static boolean isValid(String username) {
        // 先判空
        if (username == null) {
            return false;
        }
        // 去除首尾空格
        String trimName = username.trim();
        // 长度：大于0，小于等于6
        if (trimName.length() <= 0 || trimName.length() > 6) {
            return false;
        }
        // 字符校验：中文、字母、数字、下划线
        if (!trimName.matches("^[a-zA-Z0-9_\u4e00-\u9fa5]+$")) {
            return false;
        }
        // 禁止纯数字
        if (trimName.matches("^\\d+$")) {
            return false;
        }
        // 保留字拦截（忽略大小写）
        String lowerName = trimName.toLowerCase();
        if (BAN_WORD_LIST.contains(lowerName)) {
            return false;
        }
        return true;
    }
}
