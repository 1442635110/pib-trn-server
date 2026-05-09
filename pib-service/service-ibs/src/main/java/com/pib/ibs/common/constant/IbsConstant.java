package com.pib.ibs.common.constant;

import java.math.BigDecimal;
import java.util.UUID;

public class IbsConstant {

	/* 账户状态为0 */
	public static final Integer STATUS_0 = 0;

	/* 账户状态为1 */
	public static final Integer STATUS_1 = 1;

	/* 登录用户类型为1 */
	public static final Integer TYPE_ADMIN = 1;

	/* 登录用户类型为2 */
	public static final Integer TYPE_USER = 2;

	/* 银行卡类型为1 */
	public static final Integer DEBIT_CARD = 1;

	/* 银行卡类型为2 */
	public static final Integer CREDIT_CARD = 2;

	// 银行卡号生成
	public static final String mockCardNo = "622848"
			+ UUID.randomUUID().toString().replaceAll("\\D", "").substring(0, 13);

	// 通用文案
	public static final String MSG_SUCCESS = "操作成功";
	public static final String MSG_LOGOUT_SUCCESS = "退出成功";
	public static final String MSG_CHANGE_PWD_SUCCESS = "修改用户密码成功";
	public static final String MSG_CHANGE_STATUS_SUCCESS = "修改用户状态成功";

	public static final int PAGE_SIZE_DEFAULT = 10;

	public static final int PAGE_SIZE_MAX = 100;

	public static final BigDecimal SINGLE_TXN_LIMIT_DEF = new BigDecimal(1000);

	public static final BigDecimal SINGLE_TXN_LIMIT_MIN = new BigDecimal(100);

	public static final BigDecimal SINGLE_TXN_LIMIT_MAX = new BigDecimal(10000);

	public static final BigDecimal DAILY_TXN_LIMIT_DEF = new BigDecimal(5000);

	public static final BigDecimal DAILY_TXN_LIMIT_MIN = new BigDecimal(500);

	public static final BigDecimal DAILY_TXN_LIMIT_MAX = new BigDecimal(20000);
}
