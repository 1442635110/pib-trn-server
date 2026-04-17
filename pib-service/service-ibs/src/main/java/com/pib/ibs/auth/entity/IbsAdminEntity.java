package com.pib.ibs.auth.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.pib.common.datasource.entity.SmsBaseEntity;
import lombok.Data;

import java.io.Serial;
import java.util.Date;

@TableName("tb_ibs_admin_info")
@Data
public class IbsAdminEntity extends SmsBaseEntity {

    @Serial
    private static final long serialVersionUID = -8866599734819151284L;

    /* 管理员唯一标识 */
    @TableId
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
