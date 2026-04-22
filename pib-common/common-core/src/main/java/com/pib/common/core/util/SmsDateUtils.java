package com.pib.common.core.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class SmsDateUtils {

    public static final String DATE_FORMAT_YYYY_MM_DD_HH_MM_SS = "yyyy/MM/dd HH:mm:ss";

    public static final String DATE_FORMAT_YYYY_MM_DD = "yyyy/MM/dd";

    public static final String DATE_FORMAT_YYYY_MM = "yyyy/MM";

    public static final String DATE_FORMAT_YYYYMMDD = "yyyyMMdd";

    /**
     * 格式化日期
     * @param date  待格式化的日期
     * @param format  格式
     * @return  格式化后的日期
     */
    public static String formatDate(Date date, String format) {
        if (date == null) {
            return null;
        }
        if (format == null || format.isEmpty()) {
            format = DATE_FORMAT_YYYY_MM_DD_HH_MM_SS;
        }
        SimpleDateFormat sdf = new SimpleDateFormat(format);
        return sdf.format(date);
    }

    /**
     * 获取日期字符串
     * @param date  日期
     * @return  格式化后的日期字符串
     */
    public static String formatDateToYYYYMMDD(Date date) {
        return formatDate(date, DATE_FORMAT_YYYYMMDD);
    }

    /**
     * 将日期和时间字符串组合成完整的Date对象
     * @param baseDate 基准日期
     * @param timeStr 时间字符串 HH:mm:ss
     * @return 完整的Date对象，如果任一参数为空则返回null
     */
    public static Date parseTimeWithDate(Date baseDate, String timeStr) {
        if (baseDate == null || timeStr == null || timeStr.trim().isEmpty()) {
            return null;
        }

        try {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(baseDate);

            String[] timeParts = timeStr.split(":");
            if (timeParts.length == 3) {
                int hour = Integer.parseInt(timeParts[0]);
                int minute = Integer.parseInt(timeParts[1]);
                int second = Integer.parseInt(timeParts[2]);

                calendar.set(Calendar.HOUR_OF_DAY, hour);
                calendar.set(Calendar.MINUTE, minute);
                calendar.set(Calendar.SECOND, second);
                calendar.set(Calendar.MILLISECOND, 0);

                return calendar.getTime();
            }
        } catch (NumberFormatException e) {
            return null;
        }

        return null;
    }
}
