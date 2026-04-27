package com.pib.ibs.auth.controller;

import com.pib.ibs.auth.constant.IbsAuthErrConstant;
import com.pib.ibs.auth.model.req.IbsLoginReq;
import com.pib.ibs.auth.service.IIbsLoginService;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.resp.IbsResultResp;
import com.pib.ibs.auth.service.IIbsUserLoginService;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class IbsAuthController {

    @Autowired
    IIbsLoginService iIbsLoginService;
    
    @Autowired
	IIbsUserLoginService iIbsUserLoginService;

    @PostMapping("/admin/login")
    public IbsResultResp<String> adminLogin(@RequestBody IbsLoginReq ibsLoginReq) {

        if (ibsLoginReq == null || ibsLoginReq.getUsername() == null || ibsLoginReq.getPassword() == null){
            return IbsResultResp.error(IbsErrorCode.LOGIN_EMPTY, IbsAuthErrConstant.ADMIN_ACCOUNT_AND_PASSWORD_NOT_EXIST);
        }
        return iIbsLoginService.login(ibsLoginReq);
    }
    
    @PostMapping("/user/login")
	public IbsResultResp<Map<String, Object>> userLogin(@RequestBody IbsLoginReq ibsLoginReq) {

		if (ibsLoginReq == null || ibsLoginReq.getUsername() == null || ibsLoginReq.getPassword() == null) {
			return IbsResultResp.error(IbsErrorCode.LOGIN_EMPTY,
					IbsAuthErrConstant.USER_ACCOUNT_AND_PASSWORD_NOT_EXIST);
		}
		return iIbsUserLoginService.login(ibsLoginReq);
	}
    
    @PostMapping("/user/logout")
    public IbsResultResp<String> userLogout(@RequestHeader("Token") String token) {
        return iIbsUserLoginService.logout(token);
    }
}
