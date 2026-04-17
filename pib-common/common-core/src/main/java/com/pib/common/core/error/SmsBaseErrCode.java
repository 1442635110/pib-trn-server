package com.pib.common.core.error;

public enum SmsBaseErrCode implements ISmsErrCode{
    SYSTEM_ERROR("SMS-VJ-00001", "系统异常，请稍后重试"),
    INTERNAL_ERROR("SMS-VJ-00002", "网络超时，请稍后重试"),
    NO_RESOURCE_FOUNT("SMS-VJ-00003", "资源不存在-"),
    UNKNOWN_EXCEPTION("SMS-VJ-99999", "未知异常");

    private String code;

    private String msg;

    SmsBaseErrCode(String code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    @Override
    public String getCode() {
        return this.code;
    }

    @Override
    public String getMsg() {
        return this.msg;
    }

}
