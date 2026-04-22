package com.pib.common.core.base.model;

import com.pib.common.core.base.enums.SmsResultMsgEnum;
import com.pib.common.core.base.enums.SmsResultStatusEnum;
import com.pib.common.core.error.ISmsErrCode;
import com.pib.common.core.langue.SmsI18nMessageUtil;
import com.pib.common.core.util.SmsStringUtils;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
public class SmsBaseResp<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = -5209600071210485119L;

    @Schema(title = "编码：200表示成功，其他值表示失败")
    private String rtnCode = SmsResultStatusEnum.request_000000.getStatus();

    @Schema(title = "消息内容, success-接口交易成功/failed-接口交易失败")
    private String rtnMsg = SmsResultMsgEnum.success.toString();

    @Schema(title = "响应时间")
    private Date responceTime = new Date();

    @Schema(title = "响应数据")
    private T data;

    public SmsBaseResp<T> ok() {
        return this;
    }

    public SmsBaseResp<T> ok(T data) {
        this.setData(data);
        return this;
    }

    public SmsBaseResp<T> failed() {
        this.rtnCode = SmsResultStatusEnum.request_999999.getStatus();
        this.rtnMsg = SmsResultMsgEnum.failed.toString();
        return this;
    }

    public SmsBaseResp<T> failed(T data) {
        this.rtnCode = SmsResultStatusEnum.request_999999.getStatus();
        this.rtnMsg = SmsResultMsgEnum.failed.toString();
        this.setData(data);
        return this;
    }

    public SmsBaseResp<T> exception(ISmsErrCode smsErrCode) {
        this.rtnCode = SmsResultStatusEnum.request_999999.getStatus();
        this.rtnMsg = SmsResultMsgEnum.failed.toString();
        String errMsg = SmsI18nMessageUtil.getMessageDefaultNull(smsErrCode.getCode());
        errMsg = SmsStringUtils.isEmpty(errMsg) ? smsErrCode.getMsg() : errMsg;
        this.setData((T) new SmsBaseErrResp(smsErrCode.getCode(), errMsg));
        return this;
    }

	public String getRtnCode() {
		return rtnCode;
	}

	public void setRtnCode(String rtnCode) {
		this.rtnCode = rtnCode;
	}

	public String getRtnMsg() {
		return rtnMsg;
	}

	public void setRtnMsg(String rtnMsg) {
		this.rtnMsg = rtnMsg;
	}

	public Date getResponceTime() {
		return responceTime;
	}

	public void setResponceTime(Date responceTime) {
		this.responceTime = responceTime;
	}

	public T getData() {
		return data;
	}

	public void setData(T data) {
		this.data = data;
	}
    
    
}
