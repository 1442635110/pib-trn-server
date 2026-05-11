package com.pib.ibs.common.resp;

import com.pib.ibs.common.err.IbsErrorCode;
import io.swagger.v3.oas.annotations.media.Schema;

import java.text.MessageFormat;
import java.util.Date;

@Schema(description = "统一API响应结构")
public class IbsResultResp<T> {

    @Schema(description = "响应状态码", example = "200")
    private int code;

    @Schema(description = "响应错误码", example = "CONFIG_001")
    private String errCode;

    @Schema(description = "响应消息", example = "操作成功")
    private String msg;

    @Schema(description = "时间戳", example = "2026-05-09T03:18:05.156Z")
    private Date responseTime = new Date();

    @Schema(description = "数据载体")
    private T data;

    public static <T> IbsResultResp<T> success() {
        return success(null);
    }

    public static <T> IbsResultResp<T> success(T data) {
        IbsResultResp<T> r = new IbsResultResp<>();
        r.setCode(200);
        r.setMsg("操作成功");
        r.setData(data);
        return r;
    }

    public static <T> IbsResultResp<T> error(IbsErrorCode code) {
        IbsResultResp<T> r = new IbsResultResp<>();
        r.code = code.getCode();
        r.msg = code.getMsg();
        return r;
    }

    public static <T> IbsResultResp<T> error(IbsErrorCode code, String errCode) {
        IbsResultResp<T> r = new IbsResultResp<>();
        r.code = code.getCode();
        r.msg = code.getMsg();
        r.errCode = errCode;
        return r;
    }

    public static <T> IbsResultResp<T> error(IbsErrorCode code, String errCode, String... params) {
        IbsResultResp<T> r = new IbsResultResp<>();
        r.code = code.getCode();
        if (params != null && params.length > 0){
            r.msg = MessageFormat.format(code.getMsg(), params);
        }else {
            r.msg = code.getMsg();
        }
        r.errCode = errCode;
        return r;
    }

	public int getCode() {
		return code;
	}

	public void setCode(int code) {
		this.code = code;
	}

	public String getErrCode() {
		return errCode;
	}

	public void setErrCode(String errCode) {
		this.errCode = errCode;
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}

	public Date getResponseTime() {
		return responseTime;
	}

	public void setResponseTime(Date responseTime) {
		this.responseTime = responseTime;
	}

	public T getData() {
		return data;
	}

	public void setData(T data) {
		this.data = data;
	}
    
    
}
