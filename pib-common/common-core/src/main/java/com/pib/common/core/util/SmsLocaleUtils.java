package com.pib.common.core.util;

import java.util.Locale;

public class SmsLocaleUtils {

    /**
     * 默认语言类型-简体中文
     */
    public static final Locale DEFAULT_LOCALE = Locale.SIMPLIFIED_CHINESE;

    /**
     * 语言类型-英文
     */
    public static final String LANGTYPE_ENG = "EN";
    /**
     * 诺言类型-繁体中文
     */
    public static final String LANGTYPE_CHI = "TC";
    /**
     * 语言类型-简体中文
     */
    public static final String LANGTYPE_SCH = "SC";
    /**
     * 语言类型-简体中文
     */
    public static final String LANGTYPE_CN = "CN";
    /**
     * 语言类型-繁体中文
     */
    public static final String LANGTYPE_TW = "TW";

    public final static Locale LOCALE_T_CHINESE = new Locale("zh", "TW");

    public final static Locale LOCALE_S_CHINESE = new Locale("zh", "CN");

    public static final Locale LOCALE_EN = new Locale("us", "US");

    public static Locale getLocale(String langType) {
        switch (langType) {
            case LANGTYPE_CHI:
            case LANGTYPE_TW:
                return LOCALE_T_CHINESE;
            case LANGTYPE_SCH:
            case LANGTYPE_CN:
                return LOCALE_S_CHINESE;
            default:
                return LOCALE_EN;
        }
    }
}
