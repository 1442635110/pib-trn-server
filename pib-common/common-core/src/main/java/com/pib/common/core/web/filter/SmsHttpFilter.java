package com.pib.common.core.web.filter;

import com.pib.common.core.constant.SmsFrameworkConstant;
import com.pib.common.core.tl.SmsVariableThreadLocal;
import com.pib.common.core.util.SmsIpUtils;
import com.pib.common.core.web.SmsCachedRequestWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.util.ContentCachingResponseWrapper;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * HTTP 请求响应日志过滤器
 * 用于记录前端请求和后端响应的详细信息
 */
@Slf4j
public class SmsHttpFilter extends SmsBaseFilter{

	private static Logger log = LoggerFactory.getLogger(SmsHttpFilter.class);
	
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        ContentCachingResponseWrapper wrapperResponse = new ContentCachingResponseWrapper(response);
        long startTime = System.currentTimeMillis();
        try {
            String requestId = SmsVariableThreadLocal.getAttribute(SmsFrameworkConstant.PUB_THREAD_KEY_ID);
            StringBuilder requestMsg = new StringBuilder("请求数据\n========== [HTTP REQUEST] [ ").append(requestId).append("] ==========\n");
            requestMsg.append("URI         : ").append(request.getRequestURI()).append("\n");
            requestMsg.append("Method      : ").append(request.getMethod()).append("\n");
            requestMsg.append("RemoteAddr  : ").append(SmsIpUtils.getIpAddress(request)).append("\n");
            requestMsg.append("content-type: ").append(request.getContentType()).append("\n");

            if (!isMultipart(request)) {
                SmsCachedRequestWrapper requestWrapper = new SmsCachedRequestWrapper(request);
                requestMsg.append("Request Body: ").append(getRequestBody(requestWrapper)).append("\n");
                requestMsg.append("=============================================================================");
                log.info(requestMsg.toString());
                filterChain.doFilter(requestWrapper, wrapperResponse);
            }else {
                //ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(request);
                requestMsg.append("Request is a multipart/form-data, skipping body logging.").append("\n");
                requestMsg.append("=============================================================================");
                log.info(requestMsg.toString());
                filterChain.doFilter(request, wrapperResponse);
            }

            logResponse(wrapperResponse, requestId, System.currentTimeMillis() - startTime);
        }finally {
            //响应内容发送给客户端
            wrapperResponse.copyBodyToResponse();
        }
    }


    public String getRequestBody(HttpServletRequestWrapper cachedBodyHttpServletRequest) throws IOException {
        String method = cachedBodyHttpServletRequest.getMethod().toUpperCase();
        String body = "";

        if ("POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method)) {
            String contentType = cachedBodyHttpServletRequest.getContentType();
            if (contentType != null && contentType.contains("application/json")) {
                body = cachedBodyHttpServletRequest.getReader().lines().reduce("", (accumulator, actual) -> accumulator + actual);
                // 格式化 JSON
                Object jsonObject = objectMapper.readValue(body, Object.class);
                body = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonObject);
                // 过滤敏感字段
                return filterSensitiveData(body);
            }
        }
        return body;
    }

    /**
     * 记录响应信息
     */
    private void logResponse(ContentCachingResponseWrapper response, String requestId, long duration) {
        StringBuilder responseMsg = new StringBuilder("响应数据\n========== [HTTP RESPONSE] [").append(requestId).append("] ==========\n");
        responseMsg.append("Status      : ").append(response.getStatus()).append("\n");
        responseMsg.append("Duration    : ").append(duration).append(" ms\n");
        byte[] content = response.getContentAsByteArray();
        if (content.length > 0) {
            try {
                String body = new String(content, StandardCharsets.UTF_8);
                // 检查是否是 JSON 格式
                String contentType = response.getContentType();
                if (contentType != null && contentType.contains("application/json")) {
                    try {
                        // 格式化 JSON
                        Object jsonObject = objectMapper.readValue(body, Object.class);
                        body = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonObject);

                    } catch (Exception e) {
                        // 不是有效 JSON，保持原样
                    }
                }
                // 过滤敏感数据
                body = filterSensitiveData(body);

                // 限制响应体长度（避免日志过大）
                if (body.length() > 5000) {
                    body = body.substring(0, 5000) + "\n... [truncated " + (body.length() - 5000) + " characters]";
                }

                responseMsg.append("responce   : ").append(body).append("\n");
            } catch (Exception e) {
                responseMsg.append("responce   : [Failed to parse response body: ").append(e.getMessage()).append("]\n");
            }
        }
        responseMsg.append("=============================================================================");
       // log.info(responseMsg.toString());
    }

    /**
     * 过滤敏感数据
     */
    private String filterSensitiveData(String jsonBody) {
        if (jsonBody == null || jsonBody.isEmpty()) {
            return jsonBody;
        }

        String[] sensitiveFields = {"password", "passwd", "secret", "token", "accessToken",
                "refreshToken", "authorization", "credentials"};

        String filteredBody = jsonBody;
        for (String field : sensitiveFields) {
            // 简单替换，实际项目中可能需要更复杂的 JSON 解析
            filteredBody = filteredBody.replaceAll(
                    "(\"(?i)" + field + "\"\\s*:\\s*\")([^\"]*)(\")",
                    "$1***SENSITIVE***$3"
            );
        }
        return filteredBody;
    }

    private boolean isMultipart(HttpServletRequest request) {
        String contentType = request.getContentType();
        return contentType != null && contentType.startsWith("multipart/form-data");
    }
}
