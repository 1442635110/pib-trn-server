package com.pib.common.core.util;

public class SmsStringUtils {
    public static boolean isEmpty(String str){
        return (str == null || str.length() == 0);
    }

    public static boolean isEmpty(Object[] obj){
        return (obj == null || obj.length == 0);
    }

    public static boolean isNotBlank(CharSequence cs) {
        return !isBlank(cs);
    }

    public static boolean isBlank(CharSequence cs) {
        int strLen = length(cs);
        if (strLen == 0) {
            return true;
        } else {
            for (int i = 0; i < strLen; ++i) {
                if (!Character.isWhitespace(cs.charAt(i))) {
                    return false;
                }
            }

            return true;
        }
    }

    public static int length(CharSequence cs) {
        return cs == null ? 0 : cs.length();
    }
}
