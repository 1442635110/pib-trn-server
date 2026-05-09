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
	
	 /**
     * 获取当前登录管理员的ID（仅当 userType = 1 时有效）
     * @return 管理员ID，如果不是管理员则返回 null
     */
    public static Long getCurrentAdminId() {
        LoginUserDto user = getLoginUser();
        if (user != null && Integer.valueOf(1).equals(user.getUserType())) {
            return user.getUserId();  // 管理员登录时 userId 就是 adminId
        }
        return null;
    }
    
    /**
     * 获取当前登录管理员的用户名
     * @return 管理员用户名，如果不是管理员则返回 null
     */
    public static String getCurrentAdminUsername() {
        LoginUserDto user = getLoginUser();
        if (user != null && Integer.valueOf(1).equals(user.getUserType())) {
            return user.getUsername();
        }
        return null;
    }
}