package com.pib.ibs.user.model.dto;

import java.io.Serial;
import java.io.Serializable;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * @ClassName: IbsUserRegisterDto
 * @Description: 用户注册DTO
 * @author user
 * @date 2026年4月28日 14:33:02
 * @version 1.0
 */
public class IbsUserRegisterDto implements Serializable {

	@Serial
	private static final long serialVersionUID = -8105266672971854305L;
	
	@NotBlank(message = "用户名不能为空")
	private String username;

	@NotBlank(message = "真实姓名不能为空")
	private String realName;

	@NotBlank(message = "手机号不能为空")
	@Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
	private String phone;

	@NotBlank(message = "身份证不能为空")
	@Pattern(regexp = "^\\d{17}([0-9]|X|x)$", message = "身份证格式不正确")
	private String idCard;

	@NotBlank(message = "密码不能为空")
	@Pattern(
			regexp = "^(?=.*[0-9])(?=.*[a-zA-Z])[0-9a-zA-Z]{6,12}$",
			message = "密码必须6-12位，且包含字母+数字"
		)
	private String password;

	@NotNull(message = "账户类型不能为空")
	@Min(value = 1, message = "账户类型只能是1或2")
	@Max(value = 2, message = "账户类型只能是1或2")
	private Integer accountType;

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

	public Integer getAccountType() {
		return accountType;
	}

	public void setAccountType(Integer accountType) {
		this.accountType = accountType;
	}

}
