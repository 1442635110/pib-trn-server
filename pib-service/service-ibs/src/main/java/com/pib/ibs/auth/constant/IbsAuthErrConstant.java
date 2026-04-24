package com.pib.ibs.auth.constant;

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
    
    /* 用户为登录 */
    public static final String NO_LOGIN = "AUTH_001";
}
