package com.pib.ibs.user.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pib.ibs.account.entity.IbsAccountEntity;
import com.pib.ibs.auth.constant.IbsAuthErrConstant;
import com.pib.ibs.auth.model.req.IbsLoginReq;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.resp.IbsResultResp;
import com.pib.ibs.user.service.IIbsUserLoginService;

/**
 * <p>
 * 用户信息表 前端控制器
 * </p>
 *
 * @author user
 * @since 2026-04-23
 */
@RestController
@RequestMapping("/user")
public class IbsUserController {

	@Autowired
	IIbsUserLoginService iIbsUserLoginService;

	@PostMapping("/login")
	public IbsResultResp<Map<String, Object>> userLogin(@RequestBody IbsLoginReq ibsLoginReq) {

		if (ibsLoginReq == null || ibsLoginReq.getUsername() == null || ibsLoginReq.getPassword() == null) {
			return IbsResultResp.error(IbsErrorCode.LOGIN_EMPTY,
					IbsAuthErrConstant.ADMIN_ACCOUNT_AND_PASSWORD_NOT_EXIST);
		}
		return iIbsUserLoginService.login(ibsLoginReq);
	}
	
	 @PostMapping("/logout")
	    public IbsResultResp<String> logout() {
	        return iIbsUserLoginService.logout();
	    }
}
