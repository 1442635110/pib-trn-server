package com.pib.ibs.common.constant;

import java.util.regex.Pattern;

/**
 * @ClassName: IbsUserLoginConsant
 * @Description: 登录配置常量
 * @author user
 * @date 2026年4月24日 10:48:07
 * @version 1.0
 */
public class IbsAuthLoginConstant {

	// 登陆错误次数重置
	public static final int LOGIN_ERROR_COUNT_RESET = 0;

	// 登录密码错误配置
	public static final int USER_PWD_ERROR_MAX_COUNT = 3;
	public static final int USER_LOCK_HOUR = 24;
	public static final int ADMIN_PWD_ERROR_MAX_COUNT = 5;
	public static final int ADMIN_LOCK_HOUR = 48;

	// 时间常量
	public static final long ONE_HOUR_MILLIS = 1000 * 60 * 60;

	// 密码规则
	public static final int PWD_MIN_LENGTH = 6;
	public static final int PWD_MAX_LENGTH = 12;

	// 正则表达式规则
	public static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
	public static final Pattern ID_CARD_PATTERN = Pattern.compile("^\\d{17}([0-9]|X|x)$");
	public static final Pattern PWD_PATTERN = Pattern.compile("^(?=.*[0-9])(?=.*[a-zA-Z])[0-9a-zA-Z]{6,12}$");
}
