package com.pib.common.core.exception;

import com.pib.common.core.error.ISmsErrCode;

public class SmsSystemException extends SmsException {

    public SmsSystemException(String exception, Throwable cause) {
        super(exception, cause);
    }

    public SmsSystemException(String exception) {
        super(exception);
    }

    public SmsSystemException(Throwable cause){
        super(cause);
    }

    public SmsSystemException(ISmsErrCode smsErrCode) {
        super(smsErrCode);
    }

    public SmsSystemException(ISmsErrCode smsErrCode, Throwable cause) {
        super(smsErrCode, cause);
    }
}
