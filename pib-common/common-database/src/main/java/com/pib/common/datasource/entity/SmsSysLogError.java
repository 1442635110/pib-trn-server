package com.pib.common.datasource.entity;


import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 异常日志
 */
@TableName("tb_sys_log_error")
public class SmsSysLogError extends SmsSysBaseEntity {

    private static final long serialVersionUID = 1L;

    //请求URI
    private String requestUri;

    //请求方式
    private String requestMethod;

    //请求参数
    private String requestParams;

    //用户代理
    private String userAgent;

    //操作IP
    private String ip;

    //异常信息
    private String errorInfo;

    public String getRequestUri() {
        return requestUri;
    }

    public void setRequestUri(String requestUri) {
        this.requestUri = requestUri;
    }

    public String getRequestMethod() {
        return requestMethod;
    }

    public void setRequestMethod(String requestMethod) {
        this.requestMethod = requestMethod;
    }

    public String getRequestParams() {
        return requestParams;
    }

    public void setRequestParams(String requestParams) {
        this.requestParams = requestParams;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getErrorInfo() {
        return errorInfo;
    }

    public void setErrorInfo(String errorInfo) {
        this.errorInfo = errorInfo;
    }
}