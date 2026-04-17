package com.pib.common.core.langue;

import com.pib.common.core.spring.SmsSpringContextAware;
import lombok.extern.slf4j.Slf4j;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.util.StringUtils;

import java.util.Locale;

@Slf4j
public class SmsI18nMessageUtil {

	private static Logger log = LoggerFactory.getLogger(SmsI18nMessageUtil.class);
	
    private static volatile MessageSource messageSource;

    private static volatile boolean initAttempted = false; // 防止重复初始化

    private static final String DEFAULT_ERROR_MSG = "SYSTEM EXCEPTION, PLEASE TRY AGAIN";

    private static void initMessageSource() {
        if (messageSource == null && !initAttempted) {
            synchronized (SmsI18nMessageUtil.class) {
                if (messageSource == null && !initAttempted) {
                    try {
                        ApplicationContext context = SmsSpringContextAware.getApi(ApplicationContext.class);
                        if (context != null) {
                            messageSource = context.getBean(MessageSource.class);
                        }
                    } finally {
                        initAttempted = true;
                    }
                }
            }
        }
    }

    public static String getMessageDefaultMessage(String code) {
        return getMessageDefaultMessage(code, null);
    }

    public static String getMessageDefaultNull(String code) {
        return getMessageDefaultNull(code, null);
    }

    public static String getMessageDefaultNull(String code, Object[] objects) {
        return getMessageDefaultNull(code, objects, null);
    }

    public static String getMessageDefaultMessage(String code, String defaultMsg) {
        return getMessageDefaultMessage(code, defaultMsg, null);
    }

    public static String getMessageDefaultMessage(String code, String defaultMsg, Object[] objects) {
        return getMessageDefaultMessage(code, defaultMsg, objects, null);
    }

    /**
     * 根据错误码错错误信息模板获取错误信息
     * @param code 错误码
     * @param defaultMsg 如未查询到错误讯息，默认返回的错误讯息
     * @param objects 错误讯息填充参数
     * @return 错误讯息
     */
    public static String getMessageDefaultMessage(String code, String defaultMsg, Object[] objects, Locale locale) {
        if (StringUtils.isEmpty(code) && StringUtils.isEmpty(defaultMsg)) {
            return DEFAULT_ERROR_MSG;
        }
        try{
            initMessageSource();
            if (locale == null){
                locale = SmsI18nRequestLocalUtil.getRequestContextLocal();
            }
            String i18nMsg = null;
            if (StringUtils.isEmpty(defaultMsg)){
                i18nMsg = messageSource.getMessage(code, objects, locale);
            }else{
                i18nMsg = messageSource.getMessage(code, objects, defaultMsg, locale);
            }
            return StringUtils.isEmpty(i18nMsg) ? DEFAULT_ERROR_MSG : i18nMsg;
        }catch (NoSuchMessageException exception){
            if (log.isDebugEnabled()){
                log.debug("未找到错误码对应的国际化信息，错误码: {}", code, exception);
            }else {
                log.info("未找到错误码对应的国际化信息，错误码: {}", code);
            }
            return code;
        } catch (Exception e) {
            log.info("获取国际化信息时发生异常，错误码: {}", code, e);
            return code;
        }
    }


    public static String getMessageDefaultNull(String code, Object[] objects, Locale locale) {
        if (StringUtils.isEmpty(code)) {
            return null;
        }
        try{
            initMessageSource();
            if (locale == null){
                locale = SmsI18nRequestLocalUtil.getRequestContextLocal();
            }
            return messageSource.getMessage(code, objects, locale);
        }catch (NoSuchMessageException exception){
            if (log.isDebugEnabled()){
                log.debug("未找到错误码对应的国际化信息，错误码: {}", code, exception);
            }else {
                log.info("未找到错误码对应的国际化信息，错误码: {}", code);
            }
            return null;
        } catch (Exception e) {
            log.info("获取国际化信息时发生异常，错误码: {}", code, e);
            return null;
        }
    }

}
