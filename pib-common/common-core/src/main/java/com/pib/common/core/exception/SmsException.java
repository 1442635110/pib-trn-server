package com.pib.common.core.exception;

import com.pib.common.core.error.ISmsErrCode;
import com.pib.common.core.error.SmsBaseErrCode;
import com.pib.common.core.langue.SmsI18nMessageUtil;
import com.pib.common.core.util.SmsStringUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.io.Serial;
import java.io.Serializable;

@Data
@Slf4j
@EqualsAndHashCode(callSuper = true)
public class SmsException extends RuntimeException implements Serializable {

    @Serial
    private static final long serialVersionUID = -1231355710869767154L;

    private StringBuilder txPath = null;

    private String lastTxPath;

    private String lastClassName;

    private String exception;

    private String errCode;

    private Throwable throwable;

    private ISmsErrCode smsErrCode;

    public SmsException(String exception) {
        super(exception);
        this.exception = exception;
        this.errCode = SmsBaseErrCode.SYSTEM_ERROR.getCode();
        initTxPath();
        generateTraces();
    }

    public SmsException(Throwable cause) {
        super(cause);
        this.throwable = cause;
        this.exception = cause.getMessage();
        this.errCode = SmsBaseErrCode.SYSTEM_ERROR.getCode();
        initTxPath();
        generateTraces();
    }

    public SmsException(String exception, Throwable cause) {
        super(exception, cause);
        this.exception = exception;
        this.throwable = cause;
        this.errCode = SmsBaseErrCode.SYSTEM_ERROR.getCode();
        initTxPath();
        generateTraces();
    }

    public SmsException(String errCode, String exception) {
        super(exception);
        this.exception = exception;
        this.errCode = errCode;
        initTxPath();
        generateTraces();
    }

    public SmsException(ISmsErrCode smsErrCode) {
        super(getErrMsg(smsErrCode == null ? SmsBaseErrCode.SYSTEM_ERROR : smsErrCode));
        this.smsErrCode = smsErrCode;
        this.errCode = smsErrCode.getCode();
        this.exception = super.getMessage();
        initTxPath();
        generateTraces();
    }

    public SmsException(ISmsErrCode smsErrCode, Throwable cause) {
        super(getErrMsg(smsErrCode == null ? SmsBaseErrCode.SYSTEM_ERROR : smsErrCode, cause != null ? cause.getMessage(): ""),  cause);
        this.smsErrCode = smsErrCode;
        this.errCode = smsErrCode.getCode();
        this.exception = super.getMessage();
        initTxPath();
        generateTraces();
    }


    public void initTxPath() {
        txPath = new StringBuilder();
    }

    public void setTxPath(String ip_txPath) {
        if (ip_txPath != null) {
            this.txPath.append(ip_txPath);
        }
    }

    
    public StringBuilder getTxPath() {
		return txPath;
	}

	public void setTxPath(StringBuilder txPath) {
		this.txPath = txPath;
	}

	public String getLastTxPath() {
		return lastTxPath;
	}

	public void setLastTxPath(String lastTxPath) {
		this.lastTxPath = lastTxPath;
	}

	public String getLastClassName() {
		return lastClassName;
	}

	public void setLastClassName(String lastClassName) {
		this.lastClassName = lastClassName;
	}

	public String getException() {
		return exception;
	}

	public void setException(String exception) {
		this.exception = exception;
	}

	public String getErrCode() {
		return errCode;
	}

	public void setErrCode(String errCode) {
		this.errCode = errCode;
	}

	public Throwable getThrowable() {
		return throwable;
	}

	public void setThrowable(Throwable throwable) {
		this.throwable = throwable;
	}

	public ISmsErrCode getSmsErrCode() {
		return smsErrCode;
	}

	public void setSmsErrCode(ISmsErrCode smsErrCode) {
		this.smsErrCode = smsErrCode;
	}

	/**
     * 处理堆栈信息
     */
    protected void generateTraces() {
        StackTraceElement[] loc_traces = null;
        loc_traces = getThrowable() == null ? this.getStackTrace() : getThrowable().getStackTrace();
        loc_traces = SmsStringUtils.isEmpty(loc_traces) ? this.getStackTrace() : loc_traces;
        loc_traces = SmsStringUtils.isEmpty(loc_traces) ? new Exception().getStackTrace() : loc_traces;
        String loc_className = loc_traces[0].getClassName();
        String loc_methodName = loc_traces[0].getMethodName() + "(line:" + loc_traces[0].getLineNumber() + ")";
        StackTraceElement stackTraceElement = SmsExceptionUtils.getStackTrace(loc_traces);
        this.lastClassName = stackTraceElement.getClassName();
        this.lastTxPath = loc_className + "." + loc_methodName;
    }

    protected static String getErrMsg(ISmsErrCode smsErrCode){
        String errMsg = SmsI18nMessageUtil.getMessageDefaultNull(smsErrCode.getCode());
        return SmsStringUtils.isEmpty(errMsg) ? smsErrCode.getMsg() : errMsg;
    }

    protected static String getErrMsg(ISmsErrCode smsErrCode, String baseMsg){
        String errMsg = SmsI18nMessageUtil.getMessageDefaultNull(smsErrCode.getCode());
        StringBuilder sb = new StringBuilder(errMsg).append("--");
        if (baseMsg != null){
            sb.append(baseMsg.length() > 100 ? baseMsg.substring(0, 100) : baseMsg);
        }
        errMsg = sb.toString();
        return SmsStringUtils.isEmpty(errMsg) ? smsErrCode.getMsg() : errMsg;
    }
    
    
}
