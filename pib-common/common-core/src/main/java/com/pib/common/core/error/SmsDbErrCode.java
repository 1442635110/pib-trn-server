package com.pib.common.core.error;

public enum SmsDbErrCode implements ISmsErrCode{
    UPDATE_DB_FAILED("SMS-VJ-01001", "更新数据库失败");

    private String code;

    private String msg;

    SmsDbErrCode(String code, String msg) {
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
