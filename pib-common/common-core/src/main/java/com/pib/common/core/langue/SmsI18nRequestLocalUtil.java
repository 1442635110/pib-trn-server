package com.pib.common.core.langue;

import com.pib.common.core.tl.SmsVariableThreadLocal;
import com.pib.common.core.util.SmsLocaleUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import java.util.Locale;

@Slf4j
public class SmsI18nRequestLocalUtil {
	
	private static Logger log = LoggerFactory.getLogger(SmsI18nRequestLocalUtil.class);
	
    public static Locale getRequestContextLocal(){

        HttpServletRequest request = SmsVariableThreadLocal.getAttribute(HttpServletRequest.class);
        if (request == null) {
            return SmsLocaleUtils.DEFAULT_LOCALE;
        }
        Locale locale = (Locale) request.getAttribute("Locale");
        if (locale != null){
            return locale;
        }

        // 解析 Accept-Language 头部
        String acceptLang = request.getHeader("Accept-Language");
        if (!StringUtils.isEmpty(acceptLang)){
            locale = parseLocaleValue(acceptLang);
            request.setAttribute("Locale", locale);
            return locale;
        }
        return SmsLocaleUtils.DEFAULT_LOCALE;
    }


    private static Locale parseLocaleValue(String acceptLang){

        if (acceptLang == null || acceptLang.isEmpty()) {
            return SmsLocaleUtils.DEFAULT_LOCALE;
        }

        try {
            // 截取第一个语言标签（忽略权重参数）
            int semicolonIndex = acceptLang.indexOf(';');
            if (semicolonIndex > 0) {
                acceptLang = acceptLang.substring(0, semicolonIndex);
            }

            int commaIndex = acceptLang.indexOf(',');
            if (commaIndex > 0) {
                acceptLang = acceptLang.substring(0, commaIndex);
            }

            Locale locale = StringUtils.parseLocale(acceptLang);
            return locale != null ? locale :  SmsLocaleUtils.DEFAULT_LOCALE;
        } catch (Exception e) {
            // 记录异常日志，防止程序崩溃
            log.info("Failed to parse Accept-Language header: {} fallback to default locale.", acceptLang);
            return  SmsLocaleUtils.DEFAULT_LOCALE;
        }
    }

}
