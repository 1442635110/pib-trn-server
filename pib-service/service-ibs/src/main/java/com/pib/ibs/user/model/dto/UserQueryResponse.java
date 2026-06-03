package com.pib.ibs.user.model.dto;

import com.pib.ibs.user.model.vo.IbsUserinfoVo;

public class UserQueryResponse {
	private String correlationId;
	private IbsUserinfoVo UserData;
	private String errorMsg;

	public String getCorrelationId() {
		return correlationId;
	}

	public void setCorrelationId(String correlationId) {
		this.correlationId = correlationId;
	}

	public IbsUserinfoVo getUserData() {
		return UserData;
	}

	public void setUserData(IbsUserinfoVo UserData) {
		this.UserData = UserData;
	}

	public String getErrorMsg() {
		return errorMsg;
	}

	public void setErrorMsg(String errorMsg) {
		this.errorMsg = errorMsg;
	}

	public UserQueryResponse() {
	}

	public UserQueryResponse(String correlationId, IbsUserinfoVo UserData, String errorMsg) {
		this.correlationId = correlationId;
		this.UserData = UserData;
		this.errorMsg = errorMsg;
	}
}
