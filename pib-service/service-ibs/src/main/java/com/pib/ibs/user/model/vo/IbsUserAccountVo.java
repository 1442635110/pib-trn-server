package com.pib.ibs.user.model.vo;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 用户信息和账户信息VO
 * </p>
 *
 * @author user
 * @since 2026-04-23
 */
public class IbsUserAccountVo implements Serializable {

	@Serial
	private static final long serialVersionUID = 576099809181654596L;
	
	private Long userId;

	private String username;

	private String realName;

	private String phone;

	private String idCard;

	private Integer accountStatus;

	private String cardNumber;

	private BigDecimal balance;

	private Date createdTime;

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

	public Date getCreatedTime() {
		return createdTime;
	}

	public void setCreatedTime(Date createdTime) {
		this.createdTime = createdTime;
	}

	public Integer getAccountstatus() {
		return accountStatus;
	}

	public void setAccountstatus(Integer accountStatus) {
		this.accountStatus = accountStatus;
	}

	public String getCardNumber() {
		return cardNumber;
	}

	public void setCardNumber(String cardNumber) {
		this.cardNumber = cardNumber;
	}

	public BigDecimal getBalance() {
		return balance;
	}

	public void setBalance(BigDecimal balance) {
		this.balance = balance;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

}
