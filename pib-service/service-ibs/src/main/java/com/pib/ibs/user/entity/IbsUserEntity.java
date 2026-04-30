package com.pib.ibs.user.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * <p>
 * 用户信息表
 * </p>
 *
 * @author user
 * @since 2026-04-23
 */
@TableName("tb_ibs_user_info")
public class IbsUserEntity implements Serializable {

	@Serial
	private static final long serialVersionUID = -5476212802514064108L;

	/**
	 * 用户唯一标识
	 */
	@TableId(value = "userId", type = IdType.AUTO)
	private Long userId;

	/**
	 * 用户名
	 */
	@TableField("username")
	private String username;

	/**
	 * 真实姓名
	 */
	@TableField("realName")
	private String realName;

	/**
	 * 手机号（11位数字）
	 */
	@TableField("phone")
	private String phone;

	/**
	 * 身份证号（18位数字/字母）
	 */
	@TableField("idCard")
	private String idCard;

	/**
	 * 密码（BCrypt加密）
	 */
	@TableField("password")
	private String password;

	/**
	 * 账户状态：1-正常，0-禁用
	 */
	@TableField("status")
	private Integer status;

	/**
	 * 连续登录错误次数
	 */
	@TableField("loginErrorCount")
	private Integer loginErrorCount;

	/**
	 * 账户锁定时间
	 */
	@TableField(value = "lockTime", updateStrategy = FieldStrategy.ALWAYS)
	private Date lockTime;

	/**
	 * 注册时间
	 */
	@TableField(value = "createdTime", fill = FieldFill.INSERT)
	private Date createdTime;

	/**
	 * 更新时间
	 */
	@TableField(value = "updatedTime", fill = FieldFill.INSERT_UPDATE)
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

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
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

	@Override
	public String toString() {
		return "IbsUserEntity{" + "userId = " + userId + ", username = " + username + ", realName = " + realName
				+ ", phone = " + phone + ", idCard = " + idCard + ", password = " + password + ", status = " + status
				+ ", loginErrorCount = " + loginErrorCount + ", lockTime = " + lockTime + ", createdTime = "
				+ createdTime + ", updatedTime = " + updatedTime + "}";
	}
}
