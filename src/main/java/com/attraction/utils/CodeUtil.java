package com.attraction.utils;

import com.attraction.constants.UserConstant;
import com.attraction.exception.CaptchaException;

import java.security.SecureRandom;

/**
 * 验证码字符生成器：只负责随机出码和比对，不画图、不存状态。
 *
 * <p>和 {@link CaptchaUtil}（负责把字符画成图片）分开，各管一件事；
 * 想换字符集、换长度策略，只改这个类，不影响绘图。
 */
public final class CodeUtil {

    /** 字符集：去掉容易混淆的 0 O 1 I l */
    private static final char[] CODE_CHARS =
            "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();

    private static final SecureRandom RANDOM = new SecureRandom();

    private CodeUtil() {
    }

    /**
     * 生成随机验证码字符串。
     *
     * @param length 字符个数，必须大于 0
     * @return 例如 "7K3M"
     */
    public static String generate(int length) {
        if (length <= 0) {
            throw new CaptchaException(UserConstant.CAPTCHA_ERROR);
        }
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CODE_CHARS[RANDOM.nextInt(CODE_CHARS.length)]);
        }
        return sb.toString();
    }

    /**
     * 校验用户输入是否与验证码一致：忽略大小写，忽略首尾空格。
     *
     * @param expected 生成时保存的正确答案，例如 "7K3M"
     * @param input    用户输入，例如 " 7k3m "
     * @return 一致返回 true；任一为 null 或输入为空白返回 false
     */
    public static boolean matches(String expected, String input) {
        if (expected == null || input == null) {
            return false;
        }
        String value = input.trim();
        if (value.isEmpty()) {
            return false;
        }
        return expected.equalsIgnoreCase(value);
    }
}