package com.pib.ibs.auth.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.pib.common.datasource.entity.SmsBaseEntity;
import lombok.Data;

import java.io.Serial;
import java.util.Date;

@TableName("tb_ibs_admin_info")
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

	public Long getAdminId() {
		return adminId;
	}

	public void setAdminId(Long adminId) {
		this.adminId = adminId;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getRealName() {
		return realName;
	}

	public void setRealName(String realName) {
		this.realName = realName;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Integer getLoginErrorCount() {
		return loginErrorCount;
	}

	public void setLoginErrorCount(Integer loginErrorCount) {
		this.loginErrorCount = loginErrorCount;
	}

	public Date getLockTime() {
		return lockTime;
	}

	public void setLockTime(Date lockTime) {
		this.lockTime = lockTime;
	}

	public Date getCreatedTime() {
		return createdTime;
	}

	public void setCreatedTime(Date createdTime) {
		this.createdTime = createdTime;
	}
    
}
