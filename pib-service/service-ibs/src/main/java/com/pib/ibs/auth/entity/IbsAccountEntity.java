package com.pib.ibs.auth.entity;

import java.io.Serial;
import java.math.BigDecimal;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.pib.common.datasource.entity.SmsBaseEntity;


@TableName("ibs_account")
public class IbsAccountEntity extends SmsBaseEntity {

    private static final long serialVersionUID = -1108952754394345187L;

    /* 账户唯一标识 */
    @TableId
    private Long accountId;

    /* 所属用户ID */
    private Long userId;

    /* 银行卡号（19位数字） */
    private String cardNumber;

    /* 账户类型：1-储蓄卡，2-信用卡 */
    private Integer accountType;

    /*账户余额（单位：元） */
    private BigDecimal balance;

    /* 账户状态：1-正常，0-冻结 */
    private Integer status;

    /* 开户时间 */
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
