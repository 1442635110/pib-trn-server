package com.pib.ibs.auth.model.req;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Schema(description = "转账限额配置请求")
public class IbsTransferLimitChangeReq implements Serializable {
    @Serial
    private static final long serialVersionUID = -1L;

    /* 管理员用户名 */
    @Schema(description = "管理员用户名", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String username;

    /* 此处用于二次校验管理员密码 */
    @Schema(description = "管理员密码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String password;

    @Schema(description = "限额账户", requiredMode = Schema.RequiredMode.REQUIRED, defaultValue = "",example = "6200000000000000008 or 62004500000000089")
    @Size(min = 17, max = 19)
    private String cardNumber;

    @Schema(description = "单笔限额",requiredMode = Schema.RequiredMode.REQUIRED, defaultValue = "100")
    @Min(100)
    @Max(10000)
    private BigDecimal singleLimit;

    @Schema(description = "单日限额",requiredMode = Schema.RequiredMode.REQUIRED,defaultValue = "500")
    @Min(500)
    @Max(20000)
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
