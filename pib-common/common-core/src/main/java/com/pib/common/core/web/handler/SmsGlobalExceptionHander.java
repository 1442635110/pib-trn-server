package com.pib.common.core.web.handler;

import com.pib.common.core.base.model.SmsBaseErrResp;
import com.pib.common.core.base.model.SmsBaseResp;
import com.pib.common.core.error.SmsBaseErrCode;
import com.pib.common.core.exception.SmsException;
import com.pib.common.core.exception.SmsExceptionUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import java.util.Locale;

/**
 * 全局异常处理
 */
@Slf4j
@RestControllerAdvice
public class SmsGlobalExceptionHander {

	private static Logger log = LoggerFactory.getLogger(SmsGlobalExceptionHander.class);
	
    @ExceptionHandler
    public Object handler(Throwable ip_throwable, HttpServletRequest request){
        Exception exception = SmsExceptionUtils.getException(ip_throwable);
        return getResultBeanFromException(exception, request);
    }

    public SmsBaseResp<Object> getResultBeanFromException(Exception ip_exception, HttpServletRequest request) {
        SmsBaseResp<Object> smsBaseResp = new SmsBaseResp<>().failed();
        SmsException smsException;
        if (ip_exception instanceof SmsException){
            smsException = (SmsException) ip_exception;
        }if (ip_exception instanceof NoResourceFoundException){
            smsException = new SmsException(SmsBaseErrCode.NO_RESOURCE_FOUNT.getCode(), SmsBaseErrCode.NO_RESOURCE_FOUNT.getCode() + ip_exception.getMessage());
        }else {
            Exception wrappedException = SmsExceptionUtils.getException(ip_exception);
            if (wrappedException instanceof SmsException) {
                smsException = (SmsException) wrappedException;
            } else {
                // 默认处理：未知异常
                smsException = new SmsException(SmsBaseErrCode.UNKNOWN_EXCEPTION.getCode(),
                        wrappedException.getMessage() != null ? wrappedException.getMessage() : SmsBaseErrCode.UNKNOWN_EXCEPTION.getMsg());
            }
        }

        Locale locale = LocaleContextHolder.getLocale();
        log.warn("Exception occurred at [{}:{}], URI: [{}], Message: {}",
                locale.getLanguage(), locale.getCountry(),
                request.getRequestURI(),
                smsException.getException());

        SmsBaseErrResp smsBaseErrResp = new SmsBaseErrResp(
                smsException.getErrCode() != null ? smsException.getErrCode() : SmsBaseErrCode.UNKNOWN_EXCEPTION.getCode(),
                smsException.getException() != null ? smsException.getException() : SmsBaseErrCode.UNKNOWN_EXCEPTION.getMsg());
        smsBaseResp.setData(smsBaseErrResp);
        //保存异常日志
        try {
            saveLog(smsException, request);
        } catch (Exception e) {
            //log.error("保存异常日志失败", e);
        }
        return smsBaseResp;
    }



    /**
     * 保存异常日志
     * 每个项目根据业务增强此方法
     */
    public void saveLog(Exception exception, HttpServletRequest request) {
        log.info("父类保存错误信息：{}", exception.getMessage());
    }
}
