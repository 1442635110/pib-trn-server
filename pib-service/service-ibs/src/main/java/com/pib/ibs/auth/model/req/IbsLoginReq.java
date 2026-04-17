package com.pib.ibs.auth.model.req;

import com.pib.common.core.base.model.SmsBaseReq;
import lombok.Data;

import java.io.Serial;

@Data
public class IbsLoginReq extends SmsBaseReq {

    @Serial
    private static final long serialVersionUID = 9004758248534566567L;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 超级管理员 0-非超级管理员 1-超级管理员
     */
    private String superAdmin;
}
