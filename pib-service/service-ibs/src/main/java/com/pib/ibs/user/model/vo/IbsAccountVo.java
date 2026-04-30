package com.pib.ibs.user.model.vo;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName: IbsAccountVo
 * @Description: 账户信息响应VO
 * @author user
 * @date 2026年4月24日 14:53:33
 * @version 1.0
 */
public class IbsAccountVo implements Serializable {

	@Serial
	private static final long serialVersionUID = -397199004886450904L;

	private String cardNumber;
	private Integer accountType;
	private BigDecimal balance;
	private Integer accountStatus;
	private Date createdTime;

	public String getCardNumber() {
		return cardNumber;
	}

	public void setCardNumber(String cardNumber) {
		this.cardNumber = cardNumber;
	}

	public Integer getAccountType() {
		return accountType;
	}

	public void setAccountType(Integer accountType) {
		this.accountType = accountType;
	}

	public BigDecimal getBalance() {
		return balance;
	}

	public void setBalance(BigDecimal balance) {
		this.balance = balance;
	}

	public Integer getAccountstatus() {
		return accountStatus;
	}

	public void setAccountstatus(Integer accountStatus) {
		this.accountStatus = accountStatus;
	}

	public Date getCreatedTime() {
		return createdTime;
	}

	public void setCreatedTime(Date createdTime) {
		this.createdTime = createdTime;
	}
}