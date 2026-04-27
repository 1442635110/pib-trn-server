package com.pib.ibs.auth.service;

import com.pib.ibs.auth.model.req.IbsLoginReq;
import com.pib.ibs.common.resp.IbsResultResp;

public interface IIbsLoginService {

    IbsResultResp<String> login(IbsLoginReq ibsLoginReq);
}
