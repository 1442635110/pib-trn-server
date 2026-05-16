package com.pib.ibs.common.err;

public enum IbsErrorCode {
    // 通用
    SUCCESS(200, "操作成功"),
    AUTH_REQUIRE(401, "请先登录"),
    SERVER_ERROR(500, "服务异常，请稍后重试"),

    // 登录
    LOGIN_EMPTY(400, "请输入用户名和密码"),
    LOGIN_USER_NOT_EXIST(401, "用户名不存在"),
    USER_ID_NOT_EXIST(401, "用户ID不存在"),
    LOGIN_DISABLED(403, "账户已被禁用"),
    LOGIN_LOCKED(403, "账户已锁定，请{0}小时后重试"),
    PWD_ERROR(401, "密码错误"),
    TOKEN_EXPIRED(401, "未登录或已过期，请重新登录"),

    // 密码
    PWD_OLD_ERROR(400, "原密码错误"),
    PWD_FORMAT_ERROR(400, "密码需6-12位数字+字母"),
    PWD_NOT_SAME(400, "两次输入不一致"),
    PWD_ERROR_TRY_AGAIN(401, "密码错误，还有{0}次尝试机会"),

    // 账户
    ACCOUNT_NO_DATA(200, "暂无账户/交易"),
    DATE_ILLEGAL(400, "日期范围非法"),

    // 转账
    TRANS_NAME_NOT_MATCH(400, "姓名与卡号不匹配"),
    TRANS_BALANCE_NOT_ENOUGH(400, "余额不足"),
    TRANS_SINGLE_LIMIT(400, "超出单笔限额"),
    TRANS_DAILY_LIMIT(400, "超出当日限额"),
    NOT_FOUND(404, "资源不存在"),
	
	//修改账号状态
	STATUS_ABNORMAL(400, "请输入合法状态"),
	
	//输入信息不完整或不合法
	INPUT_ERROR(400, "请输入完整合法信息"),

    // 限额
    INVALID_PARAMS( 400, "无有效请求参数"),
    INVALID_CARD_NUMBER(400, "未找到对应账号"),
    NOT_LOGIN_WITH_ADMIN(401, "未登录管理员"),
    SINGLE_TXN_LIMIT_EXCEED(400, "单笔限额超限"),
    DAILY_TXN_LIMIT_EXCEED(400, "单日限额超限"),
    ADMIN_ERROR_PASSWORD(401, "管理员密码错误"),
    INPUT_NOT_NUMBER(400, "限额输入非数字"),
    SAVE_FAILED(500, "保存失败"), 
    PHONE_ALREADY_EXIST(409, "手机账号已被绑定");

    private final int code;
    private final String msg;

    IbsErrorCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() { return code; }
    public String getMsg() { return msg; }
}
