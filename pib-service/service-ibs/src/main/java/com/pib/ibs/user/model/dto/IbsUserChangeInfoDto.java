package com.pib.ibs.user.model.dto;

import java.io.Serial;
import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.TableId;

import jakarta.validation.constraints.NotBlank;

/**
 * @ClassName: IbsUserChangeInfoDto
 * @Description: 更改用户信息DTO
 * @author user
 * @date 2026年4月28日 12:07:59
 * @version 1.0
 */
public class IbsUserChangeInfoDto implements Serializable {

	@Serial
	private static final long serialVersionUID = 6982593054629062693L;

	/* 用户唯一标识 */
	@NotBlank(message = "用户标识不能为空")
	private Long userId;

	/* 用户账号 */
	private String username;

	/* 密码（BCrypt加密）旧密码 */
	@NotBlank(message = "旧密码不能为空")
	private String oldPassword;

	/* 密码（BCrypt加密）新密码 */
	@NotBlank(message = "新密码不能为空")
	private String newPassword;

	/* 账户状态：1-正常，0-禁用 */
	private Integer status;

	/* 真实姓名 */
	private String realName;

	/* 手机号 */
	private String phone;

	/* 身份证 */
	private String idCard;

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

	public String getOldPassword() {
		return oldPassword;
	}

	public void setOldPassword(String oldPassword) {
		this.oldPassword = oldPassword;
	}

	public String getNewPassword() {
		return newPassword;
	}

	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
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

}
