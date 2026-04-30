package com.pib.ibs.common.util;

import com.pib.ibs.common.model.dto.LoginUserDto;

/**
 * 登录用户上下文 统一存放 管理员 / 个人用户
 */
public class UserContext {

	private static final ThreadLocal<LoginUserDto> LOCAL = new ThreadLocal<>();

	/**
	 * 设置当前登录用户
	 */
	public static void setLoginUser(LoginUserDto loginUserDTO) {
		LOCAL.set(loginUserDTO);
	}

	/**
	 * 获取当前登录用户
	 */
	public static LoginUserDto getLoginUser() {
		return LOCAL.get();
	}

	/**
	 * 清除上下文（防止内存泄漏）
	 */
	public static void clear() {
		LOCAL.remove();
	}

	// 快捷获取当前登录用户ID
	public static Long getLoginUserId() {
		return getLoginUser() == null ? null : getLoginUser().getUserId();
	}
}