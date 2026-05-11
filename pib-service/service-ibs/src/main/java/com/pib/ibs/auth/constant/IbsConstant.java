package com.pib.ibs.auth.constant;

import java.math.BigDecimal;

public  class IbsConstant {
	
	/*状态为1*/
	 public static final Integer STATUS_1 = 1 ;
	 
	 /*状态为2*/
	 public static final Integer STATUS_2 = 2 ;

	 /**储蓄卡*/
	 public static final Integer CARD_TYPE_1 = 1;

	 /**储蓄卡*/
	 public static final Integer CARD_TYPE_2 = 2;

	 public static final int PAGE_SIZE_DEFAULT = 10;

	 public static final int PAGE_SIZE_MAX = 100;

	 public static final BigDecimal SINGLE_TXN_LIMIT_DEF = new BigDecimal(1000);

	 public static final BigDecimal SINGLE_TXN_LIMIT_MIN = new BigDecimal(100);

	 public static final BigDecimal SINGLE_TXN_LIMIT_MAX = new BigDecimal(10000);

	 public static final BigDecimal DAILY_TXN_LIMIT_DEF = new BigDecimal(5000);

	 public static final BigDecimal DAILY_TXN_LIMIT_MIN = new BigDecimal(500);

	 public static final BigDecimal DAILY_TXN_LIMIT_MAX = new BigDecimal(20000);


}
