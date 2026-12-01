package com.attraction.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class PhoneNumberValidatorUtil {

    private static final Pattern PHONE_NUMBER_PATTERN =
            Pattern.compile("^1[3-9]\\d{9}$"); // 以1开头，第二位是3-9之间的数字，后面跟着9位数字

    public static boolean isValidPhoneNumber(String phoneNumber) {
        Matcher matcher = PHONE_NUMBER_PATTERN.matcher(phoneNumber);
        return matcher.matches();
    }
}