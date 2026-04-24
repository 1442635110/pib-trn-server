package com.pib.ibs.auth.model.dto;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.TableId;

public class IbsAdminChangeInfoDto implements Serializable {

	
	private static final long serialVersionUID = 2820262360712307860L;
	
	 /* 管理员唯一标识 */
    @TableId
    private Long adminId;

    /* 管理员账号 */
    private String username;

    /* 密码（BCrypt加密）旧密码 */
    private String oldPassword;
    
    /* 密码（BCrypt加密）新密码 */
    private String newPassword;
    
    /* 账户状态：1-正常，0-禁用 */
    private Integer status;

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

	public String getOldPassword() {
		return oldPassword;
	}

	public void setOldPassword(String oldPassword) {
		this.oldPassword = oldPassword;
	}

	public String getNewPassword() {
		return newPassword;
	}

	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}
	
	
    
    


}
