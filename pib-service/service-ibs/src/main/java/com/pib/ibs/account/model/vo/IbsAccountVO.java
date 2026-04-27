package com.pib.ibs.account.model.vo;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName: IbsAccountVo
 * @Description: 账户信息响应VO
 * @author user
 * @date 2026年4月24日 14:53:33
 * @version 1.0
 */
public class IbsAccountVO {

    private Long accountId;
    private Long userId;
    private String cardNumber;
    private Boolean accountType;
    private BigDecimal balance;
    private Integer status;
    private Date createdTime;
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
	public BigDecimal getBalance() {
		return balance;
	}
	public void setBalance(BigDecimal balance) {
		this.balance = balance;
	}
	public Integer getStatus() {
		return status;
	}
	public void setStatus(Integer status) {
		this.status = status;
	}
	public Date getCreatedTime() {
		return createdTime;
	}
	public void setCreatedTime(Date createdTime) {
		this.createdTime = createdTime;
	}
}