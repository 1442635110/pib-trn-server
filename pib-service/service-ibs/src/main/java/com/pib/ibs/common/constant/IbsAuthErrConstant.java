package com.pib.ibs.common.constant;

public class IbsAuthErrConstant {

	/* 管理员账号为空或密码为空 */
	public static final String ADMIN_ACCOUNT_AND_PASSWORD_NOT_EXIST = "ADMIN_001";

	/* 管理员账号不存在 */
	public static final String ADMIN_ACCOUNT_NOT_EXIST = "ADMIN_002";

	/* 管理员账号已禁用 */
	public static final String ADMIN_ACCOUNT_DISABLED = "ADMIN_003";

	/* 管理员密码错误（未达锁定次数） */
	public static final String ADMIN_PASSWORD_ERROR = "ADMIN_004";

	/* 管理员账号已锁定 */
	public static final String ADMIN_ACCOUNT_LOCKED = "ADMIN_005";

	/* 系统异常 */
	public static final String SYS_ERROR = "SYS_001";

	public static final String NOT_FOUND = "SYS_002";

	/* 用户未登录 */
	public static final String NO_LOGIN = "AUTH_001";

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

	/* 用户密码不符合格式要求 */
	public static final String USER_PASSWORD_FORMAT_ERROR = "USER_006";

	/* 用户Token 过期 */
	public static final String USER_TOKEN_EXPIRED = "USER_007";

	/* 用户修改密码时原密码错误 */
	public static final String USER_OLD_PASSWORD_MISMATCH = "USER_008";

	/* 用户账号状态不存在 */
	public static final String USER_STATUS_NOT_EXIST = "USER_009";

	/* 用户名下账号不存在 */
	public static final String USER_BANKACCOUNT_NOT_EXIST = "USER_010";

	/* 用户手机号已被他人绑定 */
	public static final String USER_PHONE_ALREADY_EXIST = "USER_011";

	public static final String INVALID_PARAMS = "SE_001";

	public static final String INVALID_CARD_NUMBER = "SE_002";

	/* 未登录管理员 401 */
	public static final String NOT_LOGIN_WITH_ADMIN = "AUTH_002";

	/* 单笔限额超限 400 */
	public static final String SINGLE_TXN_LIMIT_EXCEED = "CONFIG_001";

	/* 单日限额超限 400 */
	public static final String DAILY_TXN_LIMIT_EXCEED = "CONFIG_002";

	/* 管理员密码错误 401 */
	public static final String ADMIN_ERROR_PASSWORD = "CONFIG_003";

	/* 输入非数字 400 */
	public static final String INPUT_NOT_NUMBER = "CONFIG_004";

	/* 保存失败 500 */
	public static final String SAVE_FAILED = "CONFIG_005";

}
