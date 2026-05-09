package com.pib.ibs.user.model.req;

import java.io.Serializable;
import java.math.BigDecimal;

import com.pib.ibs.common.model.req.IbsBasePage;

public class IbsTransferLimitQueryReq extends IbsBasePage {
    private static final long serialVersionUID = -1L;

    private Long userId;

    private String cardNumber;

    private BigDecimal minSingleLimit;

    private BigDecimal maxSingleLimit;

    private BigDecimal minDailyLimit;

    private BigDecimal maxDailyLimit;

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

    public BigDecimal getMinSingleLimit() {
        return minSingleLimit;
    }

    public void setMinSingleLimit(BigDecimal minSingleLimit) {
        this.minSingleLimit = minSingleLimit;
    }

    public BigDecimal getMaxSingleLimit() {
        return maxSingleLimit;
    }

    public void setMaxSingleLimit(BigDecimal maxSingleLimit) {
        this.maxSingleLimit = maxSingleLimit;
    }

    public BigDecimal getMinDailyLimit() {
        return minDailyLimit;
    }

    public void setMinDailyLimit(BigDecimal minDailyLimit) {
        this.minDailyLimit = minDailyLimit;
    }

    public BigDecimal getMaxDailyLimit() {
        return maxDailyLimit;
    }

    public void setMaxDailyLimit(BigDecimal maxDailyLimit) {
        this.maxDailyLimit = maxDailyLimit;
    }
}
