package com.pib.ibs.auth.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pib.ibs.auth.constant.IbsAuthErrConstant;
import com.pib.ibs.auth.model.dto.IbsAdminChangeInfoDto;
import com.pib.ibs.auth.model.dto.IbsAdminDto;
import com.pib.ibs.auth.model.req.IbsLoginReq;
import com.pib.ibs.auth.service.IIbsAuthChangeInfoService;
import com.pib.ibs.auth.service.IIbsAuthLoginService;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.resp.IbsResultResp;

import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "管理员登录")
@RestController
@RequestMapping("/login")
public class IbsAuthLoginController {
	
	@Autowired
	IIbsAuthLoginService ibsAuthLoginService;
	
	@Autowired
	IIbsAuthChangeInfoService ibsAuthChangeInfoService;
	

	@PostMapping("/admin")
	public IbsResultResp loginAdmin(@RequestBody IbsLoginReq ibsLoginReq) {
		if (null == ibsLoginReq) {
			return IbsResultResp.error(IbsErrorCode.LOGIN_EMPTY, IbsAuthErrConstant.NOT_FOUND);
		}
		return ibsAuthLoginService.login(ibsLoginReq);
	}
	
	
	@PostMapping("/changePwd")
	public IbsResultResp changePwd(@RequestBody IbsAdminChangeInfoDto dto) {
		return ibsAuthChangeInfoService.changePassword(dto);
	}
	
	
	@PostMapping("/changeStatus")
	public IbsResultResp changeStatus(@RequestBody IbsAdminChangeInfoDto dto) {
		return ibsAuthChangeInfoService.changeUserStatus(dto);
	}
	@PostMapping("/logout")
	public IbsResultResp logout(@RequestBody IbsAdminChangeInfoDto dto) {
		return ibsAuthChangeInfoService.logout(dto);
	}
	
}
