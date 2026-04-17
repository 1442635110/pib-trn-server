package com.pib.ibs.auth.controller;

import com.pib.ibs.auth.constant.IbsAuthErrConstant;
import com.pib.ibs.auth.model.req.IbsLoginReq;
import com.pib.ibs.auth.service.IIbsLoginService;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.resp.IbsResultResp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class IbsAuthController {

    @Autowired
    IIbsLoginService iIbsLoginService;

    @PostMapping("/admin/login")
    public IbsResultResp adminLogin(@RequestBody IbsLoginReq ibsLoginReq) {

        if (ibsLoginReq == null || ibsLoginReq.getUsername() == null || ibsLoginReq.getPassword() == null){
            return IbsResultResp.error(IbsErrorCode.LOGIN_EMPTY, IbsAuthErrConstant.ADMIN_ACCOUNT_AND_PASSWORD_NOT_EXIST);
        }
        return iIbsLoginService.login(ibsLoginReq);
    }
}
