package com.pib.ibs.account.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 银行账户信息表
 * </p>
 *
 * @author user
 * @since 2026-04-23
 */
@TableName("tb_ibs_account")
public class IbsAccountEntity implements Serializable {

	@Serial
	private static final long serialVersionUID = 1864155832739382475L;

	/**
     * 账户唯一标识
     */
    @TableId(value = "accountId", type = IdType.AUTO)
    private Long accountId;

    /**
     * 所属用户ID
     */
    @TableField("userId")
    private Long userId;

    /**
     * 银行卡号（19位数字）
     */
    @TableField("cardNumber")
    private String cardNumber;

    /**
     * 账户类型：1-储蓄卡，2-信用卡
     */
    @TableField("accountType")
    private Boolean accountType;

    /**
     * 账户余额（单位：元）
     */
    @TableField("balance")
    private BigDecimal balance;

    /**
     * 账户状态：1-正常，0-冻结
     */
    @TableField("status")
    private Integer status;

    /**
     * 开户时间
     */
    @TableField("createdTime")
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

    @Override
    public String toString() {
        return "IbsAccountEntity{" +
        "accountId = " + accountId +
        ", userId = " + userId +
        ", cardNumber = " + cardNumber +
        ", accountType = " + accountType +
        ", balance = " + balance +
        ", status = " + status +
        ", createdTime = " + createdTime +
        "}";
    }
}
