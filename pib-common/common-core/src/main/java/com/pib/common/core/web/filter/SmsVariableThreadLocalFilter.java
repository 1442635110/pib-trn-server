package com.pib.common.core.web.filter;

import com.pib.common.core.constant.SmsFrameworkConstant;
import com.pib.common.core.tl.SmsVariableThreadLocal;
import com.pib.common.core.util.SmsIdGenerateUtils;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.io.IOException;

@Slf4j
public class SmsVariableThreadLocalFilter extends SmsBaseFilter {
	
	private static Logger log = LoggerFactory.getLogger(SmsVariableThreadLocalFilter.class);
	
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        SmsVariableThreadLocal.clean();
        try {
            String traceId = String.valueOf(SmsIdGenerateUtils.nextId());
            SmsVariableThreadLocal.setAttribute(SmsFrameworkConstant.PUB_THREAD_KEY_HTTP_REQUEST, request);
            SmsVariableThreadLocal.setAttribute(SmsFrameworkConstant.PUB_THREAD_KEY_HTTP_RESPONSE, response);
            SmsVariableThreadLocal.setAttribute(SmsFrameworkConstant.PUB_THREAD_KEY_ID, traceId);
            MDC.put(SmsFrameworkConstant.PUB_THREAD_KEY_TRACE_ID, traceId);
            filterChain.doFilter(request,response);
        }finally {
            MDC.remove(SmsFrameworkConstant.PUB_THREAD_KEY_TRACE_ID);
            SmsVariableThreadLocal.removeAll();

        }
    }
}
