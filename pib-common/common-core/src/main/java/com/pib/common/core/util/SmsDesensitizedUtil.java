package com.pib.common.core.util;

/**
 * 数据脱敏工具类
 */
public class SmsDesensitizedUtil {

    // 姓名：张**
    public static String name(String name) {
        if (name == null || name.length() == 0) return "";
        if (name.length() == 1) return name;
        return name.charAt(0) + "*".repeat(name.length() - 1);
    }

    // 手机号：138****1234
    public static String phone(String phone) {
        if (phone == null || phone.length() != 11) return phone;
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }

    // 卡号：6217******1234
    public static String cardNo(String card) {
        if (card == null || card.length() < 8) return card;
        return card.substring(0, 4) + "******" + card.substring(card.length() - 4);
    }
}
