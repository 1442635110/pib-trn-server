package com.pib.ibs.common.model.dto;

import java.io.Serial;
import java.io.Serializable;

/**
 * 全局登录用户载体 1-超级管理员 2-普通用户
 */
public class LoginUserDto implements Serializable {

	@Serial
	private static final long serialVersionUID = -7390884615114920496L;

	/**
	 * 用户ID / 管理员ID
	 */
	private Long userId;

	/**
	 * 登录账号
	 */
	private String username;

	/**
	 * 账号状态 1-正常 0-禁用
	 */
	private Integer status;

	/**
	 * 身份类型 1 管理员 2 普通用户
	 */
	private Integer userType;

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Integer getUserType() {
		return userType;
	}

	public void setUserType(Integer userType) {
		this.userType = userType;
	}

}