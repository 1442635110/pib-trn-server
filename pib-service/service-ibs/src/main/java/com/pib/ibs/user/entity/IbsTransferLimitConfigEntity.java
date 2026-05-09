package com.pib.ibs.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.pib.common.datasource.entity.SmsBaseEntity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@TableName("tb_ibs_transfer_limit_config")
public class IbsTransferLimitConfigEntity extends SmsBaseEntity implements Serializable{
    /**
	 * @Field: serialVersionUID
	 * @Description: 字段说明
	 */
	private static final long serialVersionUID = -2460662915413049249L;

	/* 配置唯一标识 */
    @TableId(type = IdType.AUTO)
    private Long configId;

    /* 账户ID */
    private Long accountId;

    private String cardNumber;

    /* 用户ID */
    private Long userId;

    /* 单笔限额（单位：元），默认1000.00 */
    private BigDecimal singleLimit;

    /* 单日限额（单位：元），默认5000.00 */
    private BigDecimal dailyLimit;

    /* 更新人（管理员账号） */
    private String updatedBy;

    /* 更新时间 */
    private Date updatedTime;

    public Long getConfigId() {
        return configId;
    }

    public void setConfigId(Long configId) {
        this.configId = configId;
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

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public Date getUpdatedTime() {
        return updatedTime;
    }

    public void setUpdatedTime(Date updatedTime) {
        this.updatedTime = updatedTime;
    }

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

}
