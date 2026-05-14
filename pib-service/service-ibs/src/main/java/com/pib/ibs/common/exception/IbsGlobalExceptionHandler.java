package com.pib.ibs.common.exception;

import com.pib.ibs.common.constant.IbsAuthErrConstant;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.resp.IbsResultResp;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;


/**
 * @author sunpeishuo
 * @date 2026/4/11
 */
@RestControllerAdvice
public class IbsGlobalExceptionHandler {
	
	private static Logger log = LoggerFactory.getLogger(IbsGlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public IbsResultResp<Void> handlerReq(MethodArgumentNotValidException throwable, HttpServletRequest request) {
        log.error("req {} body校验失败, {}", request.getRequestURI(),throwable.getMessage());
        List<IbsResultResp<Void>> resultResps = throwable.getBindingResult().getAllErrors().stream().
                filter(objectError -> objectError instanceof FieldError).
                map(objectError -> ((FieldError)objectError).getField()).
                map(this::getErrorCode).
                toList();
        return  resultResps.isEmpty() ? IbsResultResp.error(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.SYS_ERROR) : resultResps.get(0);
    }

    public IbsResultResp<Void> getErrorCode(String fieldName){
        return switch (fieldName) {
            case "singleLimit" ->
                    IbsResultResp.error(IbsErrorCode.SINGLE_TXN_LIMIT_EXCEED, IbsAuthErrConstant.SINGLE_TXN_LIMIT_EXCEED);
            case "dailyLimit" ->
                    IbsResultResp.error(IbsErrorCode.DAILY_TXN_LIMIT_EXCEED, IbsAuthErrConstant.DAILY_TXN_LIMIT_EXCEED);
            default -> IbsResultResp.error(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.SYS_ERROR);
        };
    }


    @ExceptionHandler(ConstraintViolationException.class)
    public IbsResultResp<Void> handlerParam(ConstraintViolationException throwable, HttpServletRequest request) {
        log.error("req {} param校验失败, {}", request.getRequestURI(),throwable.getMessage());
        return IbsResultResp.error(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.SYS_ERROR);
    }

    @ExceptionHandler(IbsBusinessException.class)
    public IbsResultResp<Void> handlerGlobal(IbsBusinessException throwable, HttpServletRequest request) {
        log.error("req {} 业务异常, {}", request.getRequestURI(),throwable.getCode().getMsg());
        return IbsResultResp.error(throwable.getCode(),throwable.getErrCode());
    }

    @ExceptionHandler(Exception.class)
    public IbsResultResp<Void> handlerGlobal(Throwable throwable, HttpServletRequest request) {
        log.error("req {} 系统异常, {}", request.getRequestURI(),throwable.getMessage(),throwable);
        if (throwable instanceof NoResourceFoundException){
            return IbsResultResp.error(IbsErrorCode.NOT_FOUND, IbsAuthErrConstant.NOT_FOUND);
        }
        return IbsResultResp.error(IbsErrorCode.SERVER_ERROR, IbsAuthErrConstant.SYS_ERROR);
    }
}
