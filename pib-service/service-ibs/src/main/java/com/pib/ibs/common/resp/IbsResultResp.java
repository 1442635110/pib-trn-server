package com.pib.ibs.common.resp;

import com.pib.ibs.common.err.IbsErrorCode;
import lombok.Data;

import java.text.MessageFormat;
import java.util.Date;

@Data
public class IbsResultResp<T> {

    private int code;

    private String errCode;

    private String msg;

    private Date responseTime = new Date();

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
}
