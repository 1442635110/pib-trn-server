package com.pib.ibs.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.pib.common.datasource.entity.SmsBaseEntity;

import java.math.BigDecimal;
import java.util.Date;


@TableName("ibs_user")
public class IbsUserEntity extends SmsBaseEntity {

	private static final long serialVersionUID = -1L;

	/* 用户唯一标识 */
	@TableId(type = IdType.AUTO)
	private Long userId;

	/* 用户名 */
	private String username;

	/* 真实姓名 */
	private String realName;

	/* phone(11位数字) */
	private String phone;

	/* 身份证号（18位数字/字母） */
	private String idCard;

	/* 密码（BCrypt加密） */
	private String password;

	/* 账户状态：1-正常，0-禁用 */
	private Short status;

	/* 连续登录错误次数 */
	private Integer loginErrorCount;

	/* 账户锁定时间 */
	private Date lockTime;

	/* 注册时间 */
	private Date createdTime;

	/* 更新时间 */
	private Date updatedTime;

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

	public String getRealName() {
		return realName;
	}

	public void setRealName(String realName) {
		this.realName = realName;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getIdCard() {
		return idCard;
	}

	public void setIdCard(String idCard) {
		this.idCard = idCard;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public Short getStatus() {
		return status;
	}

	public void setStatus(Short status) {
		this.status = status;
	}

	public Integer getLoginErrorCount() {
		return loginErrorCount;
	}

	public void setLoginErrorCount(Integer loginErrorCount) {
		this.loginErrorCount = loginErrorCount;
	}

	public Date getLockTime() {
		return lockTime;
	}

	public void setLockTime(Date lockTime) {
		this.lockTime = lockTime;
	}

	public Date getCreatedTime() {
		return createdTime;
	}

	public void setCreatedTime(Date createdTime) {
		this.createdTime = createdTime;
	}

	public Date getUpdatedTime() {
		return updatedTime;
	}

	public void setUpdatedTime(Date updatedTime) {
		this.updatedTime = updatedTime;
	}

}
