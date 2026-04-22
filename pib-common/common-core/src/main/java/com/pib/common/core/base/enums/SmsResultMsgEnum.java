package com.pib.common.core.base.enums;

public enum SmsResultMsgEnum {

    success("success"),
    failed("failed"),
    exception("exception");

    private String msg;

    SmsResultMsgEnum(String msg) {
        this.msg = msg;
    }

    @Override
    public String toString() {
        return msg;
    }
}
