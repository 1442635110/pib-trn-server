package com.pib.ibs.common.exception;

import com.pib.common.core.web.handler.SmsGlobalExceptionHander;
import com.pib.ibs.common.constant.IbsAuthErrConstant;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.resp.IbsResultResp;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * @author sunpeishuo
 * @date 2026/4/11
 */
@RestControllerAdvice
public class IbsGlobalException extends SmsGlobalExceptionHander {

	private static Logger log = LoggerFactory.getLogger(IbsGlobalException.class);

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public IbsResultResp<Object> handleValidException(MethodArgumentNotValidException e) {
		// 获取校验失败的提示文案
		String message = e.getBindingResult().getFieldError().getDefaultMessage();
		IbsResultResp<Object> resp = IbsResultResp.error(IbsErrorCode.INPUT_ERROR);
		resp.setMsg(message);
		// 按统一格式返回给前端
		return resp;
	}

	@ExceptionHandler(NoResourceFoundException.class)
	public IbsResultResp<Object> handleNoResource(NoResourceFoundException e) {
		return IbsResultResp.error(IbsErrorCode.NOT_FOUND, IbsAuthErrConstant.NOT_FOUND);
	}

	@Override
    @ExceptionHandler
    public Object handler(Throwable ip_throwable, HttpServletRequest request) {
        log.error("全局异常捕获，请求URI: {}, 异常信息: {}", request.getRequestURI(), ip_throwable.getMessage(), ip_throwable);
        return super.handler(ip_throwable, request);
    }

	@Override
	public void saveLog(Exception exception, HttpServletRequest request) {
		super.saveLog(exception, request);
	}
}