package com.pib.ibs.common.exception;

import com.pib.common.core.exception.SmsException;
import com.pib.ibs.common.err.IbsErrorCode;

public class IbsBusinessException extends SmsException {

    private IbsErrorCode code;

    public IbsBusinessException(IbsErrorCode code,String errCode) {
        super(errCode);
        this.code = code;
    }

    public IbsErrorCode getCode() {
        return code;
    }
}
