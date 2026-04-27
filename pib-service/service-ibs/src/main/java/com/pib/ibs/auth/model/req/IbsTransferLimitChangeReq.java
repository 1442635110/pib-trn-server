package com.pib.ibs.auth.model.req;

import java.io.Serializable;
import java.math.BigDecimal;

public class IbsTransferLimitChangeReq implements Serializable {
    private static final long serialVersionUID = -1L;

    /* 管理员用户名 */
    private String username;

    /* 此处用于二次校验管理员密码 */
    private String password;

    private String cardNumber;

    private BigDecimal singleLimit;

    private BigDecimal dailyLimit;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public BigDecimal getSingleLimit() {
        return singleLimit;
    }

    public void setSingleLimit(BigDecimal singleLimit) {
        this.singleLimit = singleLimit;
    }

    public BigDecimal getDailyLimit() {
        return dailyLimit;
    }

    public void setDailyLimit(BigDecimal dailyLimit) {
        this.dailyLimit = dailyLimit;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
