package com.pib.ibs.auth.model.req;

import com.pib.common.core.base.model.SmsBaseReq;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serial;

@Schema(description = "用户登陆表单")
public class IbsLoginReq extends SmsBaseReq {

    @Serial
    private static final long serialVersionUID = 9004758248534566567L;

    /**
     * 用户名
     */
    @Schema(description = "用户名")
    private String username;

    /**
     * 密码
     */
    @Schema(description = "用户密码")
    private String password;

    /**
     * 超级管理员 0-非超级管理员 1-超级管理员
     */
    @Schema(description = "是否为管理员")
    private String superAdmin;

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getSuperAdmin() {
		return superAdmin;
	}

	public void setSuperAdmin(String superAdmin) {
		this.superAdmin = superAdmin;
	}
    
    
}
