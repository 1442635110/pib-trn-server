package com.pib.ibs.auth.service;

import org.springframework.stereotype.Service;

import com.pib.ibs.auth.model.dto.IbsAdminChangeInfoDto;
import com.pib.ibs.common.resp.IbsResultResp;


public interface IIbsAuthChangeInfoService {
	
	IbsResultResp changePassword(IbsAdminChangeInfoDto dto);
	
	IbsResultResp changeUserStatus(IbsAdminChangeInfoDto dto);
	
	IbsResultResp logout(IbsAdminChangeInfoDto dto);
	
	

}
