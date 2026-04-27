package com.pib.ibs.account.model.dto;

import java.math.BigDecimal;

/**
 * @ClassName: IbsAccountDTO
 * @Description: 账户信息入参DTO
 * @author user
 * @date 2026年4月24日 14:49:26
 * @version 1.0
 */
public class IbsAccountDTO {

    private Long accountId;

    private Long userId;
    private String cardNumber;
    private Boolean accountType;
    private Integer status;

    private BigDecimal balance;

	public Long getAccountId() {
		return accountId;
	}

	public void setAccountId(Long accountId) {
		this.accountId = accountId;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getCardNumber() {
		return cardNumber;
	}

	public void setCardNumber(String cardNumber) {
		this.cardNumber = cardNumber;
	}

	public Boolean getAccountType() {
		return accountType;
	}

	public void setAccountType(Boolean accountType) {
		this.accountType = accountType;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public BigDecimal getBalance() {
		return balance;
	}

	public void setBalance(BigDecimal balance) {
		this.balance = balance;
	}
}
