package com.pib.ibs.common.exception;

import com.pib.common.core.web.handler.SmsGlobalExceptionHander;
import com.pib.ibs.auth.constant.IbsAuthErrConstant;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.resp.IbsResultResp;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;


/**
 * @author sunpeishuo
 * @date 2026/4/11
 */
@Slf4j
@RestControllerAdvice
public class IbsGlobalException extends SmsGlobalExceptionHander {
	
	private static Logger log = LoggerFactory.getLogger(IbsGlobalException.class);
	
    @Override
    @ExceptionHandler
    public Object handler(Throwable ip_throwable, HttpServletRequest request) {
        log.warn("全局异常处理, {}", ip_throwable.getMessage());
       if (ip_throwable instanceof NoResourceFoundException){
           return IbsResultResp.error(IbsErrorCode.NOT_FOUND, IbsAuthErrConstant.NOT_FOUND);
       }

        return IbsResultResp.error(IbsErrorCode.SERVER_ERROR, IbsAuthErrConstant.SYS_ERROR);
    }

    @Override
    public void saveLog(Exception exception, HttpServletRequest request) {
        super.saveLog(exception, request);
    }
}
