package com.pib.ibs.user.model.req;

import java.io.Serializable;
import java.util.Date;

import com.pib.ibs.common.model.req.IbsBasePage;

/**
 * @ClassName: IbsUserinfoReq
 * @Description: 用户详细信息请求入参
 * @author user
 * @date 2026年5月8日 15:45:44
 * @version 1.0
 */
public class IbsUserinfoReq extends IbsBasePage implements Serializable{

	private static final long serialVersionUID = -2688441669325554177L;

	private Long userId;

	/**
	 * 用户名
	 */
	private String username;

	/**
	 * 真实姓名
	 */
	private String realName;

	/**
	 * 手机号（11位数字）
	 */
	private String phone;

	/**
	 * 身份证号（18位数字/字母）
	 */
	private String idCard;


	/**
	 * 账户状态：1-正常，0-禁用
	 */
	private Integer status;

	/**
	 * 注册时间
	 */
	private Date createdTime;

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getRealName() {
		return realName;
	}

	public void setRealName(String realName) {
		this.realName = realName;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getIdCard() {
		return idCard;
	}

	public void setIdCard(String idCard) {
		this.idCard = idCard;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public Date getCreatedTime() {
		return createdTime;
	}

	public void setCreatedTime(Date createdTime) {
		this.createdTime = createdTime;
	}


}
