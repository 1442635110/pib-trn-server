package com.pib.ibs.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.pib.common.datasource.entity.SmsBaseEntity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@TableName("tb_ibs_config_log")
public class IbsConfigLogEntity extends SmsBaseEntity implements Serializable {
    /**
	 * @Field: serialVersionUID
	 * @Description: 字段说明
	 */
	private static final long serialVersionUID = 3616732355043575865L;

	/* 配置日志唯一标识 */
    @TableId(type = IdType.AUTO)
    private Long configLogId;

    /* 操作人（管理员账号） */
    private String operator;

    private Long userId;

    private Long accountId;

    private String cardNumber;

    /* 修改前单笔限额 */
    private BigDecimal oldSingleLimit;

    /* 修改后单笔限额 */
    private BigDecimal newSingleLimit;

    /* 修改前单日限额 */
    private BigDecimal oldDailyLimit;

    /* 修改后单日限额 */
    private BigDecimal newDailyLimit;

    /* 操作时间 */
    private Date operationTime;

    public Long getConfigLogId() {
        return configLogId;
    }

    public void setConfigLogId(Long configLogId) {
        this.configLogId = configLogId;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public BigDecimal getOldSingleLimit() {
        return oldSingleLimit;
    }

    public void setOldSingleLimit(BigDecimal oldSingleLimit) {
        this.oldSingleLimit = oldSingleLimit;
    }

    public BigDecimal getNewSingleLimit() {
        return newSingleLimit;
    }

    public void setNewSingleLimit(BigDecimal newSingleLimit) {
        this.newSingleLimit = newSingleLimit;
    }

    public BigDecimal getOldDailyLimit() {
        return oldDailyLimit;
    }

    public void setOldDailyLimit(BigDecimal oldDailyLimit) {
        this.oldDailyLimit = oldDailyLimit;
    }

    public BigDecimal getNewDailyLimit() {
        return newDailyLimit;
    }

    public void setNewDailyLimit(BigDecimal newDailyLimit) {
        this.newDailyLimit = newDailyLimit;
    }

    public Date getOperationTime() {
        return operationTime;
    }

    public void setOperationTime(Date operationTime) {
        this.operationTime = operationTime;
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

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

}
