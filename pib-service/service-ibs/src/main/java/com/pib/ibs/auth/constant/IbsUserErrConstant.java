package com.pib.ibs.auth.constant;

/**
 * @ClassName: IbsUserErrConstant
 * @Description: 用户登录错误常量
 * @author user
 * @date 2026年4月23日 10:02:39
 * @version 1.0
 */
public class IbsUserErrConstant {

	/* 用户账号为空或密码为空 */
	public static final String USER_ACCOUNT_AND_PASSWORD_NOT_EXIST = "USER_001";

	/* 用户账号不存在 */
	public static final String USER_ACCOUNT_NOT_EXIST = "USER_002";

	/* 用户账号已禁用 */
	public static final String USER_ACCOUNT_DISABLED = "USER_003";

	/* 用户密码错误（未达锁定次数） */
	public static final String USER_PASSWORD_ERROR = "USER_004";

	/* 用户账号已锁定 */
	public static final String USER_ACCOUNT_LOCKED = "USER_005";

}
