package com.pib.ibs.user.model.dto;

public class UserQueryRequest {
	private String correlationId;
	private Long UserId;

	public String getCorrelationId() {
		return correlationId;
	}

	public void setCorrelationId(String correlationId) {
		this.correlationId = correlationId;
	}

	public Long getUserId() {
		return UserId;
	}

	public void setUserId(Long UserId) {
		this.UserId = UserId;
	}

	public UserQueryRequest(String correlationId, Long UserId) {
		this.correlationId = correlationId;
		this.UserId = UserId;
	}

	public UserQueryRequest() {
	}
}
