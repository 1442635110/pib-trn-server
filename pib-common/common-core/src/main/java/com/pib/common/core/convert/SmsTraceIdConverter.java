package com.pib.common.core.convert;

import ch.qos.logback.classic.pattern.ClassicConverter;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.springframework.util.StringUtils;

public class SmsTraceIdConverter extends ClassicConverter {

    @Override
    public String convert(ILoggingEvent event) {
        String traceId = event.getMDCPropertyMap().get("traceId");
        // 如果 traceId 为空或 null，返回空字符串（不显示方括号）
        if (!StringUtils.hasText(traceId)) {
            return "";
        }
        return "[" + traceId + "]";
    }
}
