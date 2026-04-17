package com.pib.common.core.base.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 异常信息封装数据对象
 */
@Data
@Schema(description = "异常响应数据")
public class SmsBaseErrResp implements Serializable {

    @Serial
    private static final long serialVersionUID = -3579675582056011514L;

    @Schema(description = "自定义错误码")
    private String errCode;

    @Schema(description = "自定义错误信息")
    private String errMsg;

    public SmsBaseErrResp() {
    }

    public SmsBaseErrResp(String errCode, String errMsg) {
        this.errCode = errCode;
        this.errMsg = errMsg;
    }
}