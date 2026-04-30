package com.pib.ibs.auth.controller;

import com.pib.ibs.auth.model.req.IbsLoginReq;
import com.pib.ibs.auth.service.IIbsLoginService;
import com.pib.ibs.common.constant.IbsAuthErrConstant;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.resp.IbsResultResp;
import com.pib.ibs.user.model.dto.IbsUserChangeInfoDto;

import io.swagger.v3.oas.annotations.tags.Tag;

import com.pib.ibs.auth.service.IIbsUserLoginService;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "认证管理", description = "管理员登录、用户登录、登出、修改密码")
@RestController
@RequestMapping("/auth")
public class IbsAuthController {

	@Autowired
	IIbsLoginService iIbsLoginService;

	@Autowired
	IIbsUserLoginService iIbsUserLoginService;

	// ——————— 管理员认证 ———————

	@PostMapping("/admin/login")
	public IbsResultResp<String> adminLogin(@RequestBody IbsLoginReq ibsLoginReq) {

		if (ibsLoginReq == null || ibsLoginReq.getUsername() == null || ibsLoginReq.getPassword() == null) {
			return IbsResultResp.error(IbsErrorCode.LOGIN_EMPTY,
					IbsAuthErrConstant.ADMIN_ACCOUNT_AND_PASSWORD_NOT_EXIST);
		}
		return iIbsLoginService.login(ibsLoginReq);
	}

	@PostMapping("/admin/logout")
	public IbsResultResp<String> adminLogout() {
		return iIbsLoginService.logout();
	}

	@PostMapping("/admin/updateStatus")
	public IbsResultResp<String> updateUserStatus(@RequestBody IbsUserChangeInfoDto dto) {
		return iIbsLoginService.updateUserStatus(dto);
	}

	// ——————— 普通用户认证 ———————

	@PostMapping("/user/login")
	public IbsResultResp<Map<String, Object>> userLogin(@RequestBody IbsLoginReq ibsLoginReq) {

		if (ibsLoginReq == null || ibsLoginReq.getUsername() == null || ibsLoginReq.getPassword() == null) {
			return IbsResultResp.error(IbsErrorCode.LOGIN_EMPTY,
					IbsAuthErrConstant.USER_ACCOUNT_AND_PASSWORD_NOT_EXIST);
		}
		return iIbsUserLoginService.login(ibsLoginReq);
	}

	@PostMapping("/user/logout")
	public IbsResultResp<String> userLogout() {
		return iIbsUserLoginService.logout();
	}

	@PostMapping("/user/changePwd")
	public IbsResultResp<String> changeUserPwd(@RequestBody IbsUserChangeInfoDto dto) {
		return iIbsUserLoginService.updateUserPwd(dto);
	}
}
