package com.pib.common.datasource.entity;


import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 异常日志
 */
@Data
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

}