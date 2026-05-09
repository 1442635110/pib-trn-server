package com.pib.ibs.user.model.req;

import java.io.Serializable;
import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;

public class IbsTransferLimitChangeReq implements Serializable {
  
	private static final long serialVersionUID = 487072137451616387L;

	@NotBlank(message = "卡号不能为空")
	private String cardNumber;

    private BigDecimal singleLimit;

    private BigDecimal dailyLimit;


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

}
