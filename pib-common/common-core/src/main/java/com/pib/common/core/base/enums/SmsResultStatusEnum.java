package com.pib.common.core.base.enums;

public enum SmsResultStatusEnum {

    request_000000("REQUEST SUCCESS", "000000"),
    request_999999("REQUEST BAD", "999999");

    private String statusMsg;

    private String status;

    SmsResultStatusEnum(String statusMsg, String status) {
        this.statusMsg = statusMsg;
        this.status = status;
    }

    public String getStatusMsg() {
        return statusMsg;
    }

    public String getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return statusMsg;
    }
}
