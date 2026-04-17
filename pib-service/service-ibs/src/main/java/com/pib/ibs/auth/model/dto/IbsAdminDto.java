package com.pib.ibs.auth.model.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
public class IbsAdminDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 7297857718724295792L;

    /* 管理员唯一标识 */
    private Long adminId;

    /* 管理员账号 */
    private String username;

    /* 密码（BCrypt加密） */
    private String password;

    /* 管理员姓名 */
    private String realName;

    /* 账户状态：1-正常，0-禁用 */
    private Integer status;

    /* 连续登录错误次数 */
    private Integer loginErrorCount;

    /* 账户锁定时间 */
    private Date lockTime;

    /* 创建时间 */
    private Date createdTime;

}
