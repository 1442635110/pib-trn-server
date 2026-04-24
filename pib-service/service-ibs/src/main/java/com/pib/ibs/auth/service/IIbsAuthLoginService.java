package com.pib.ibs.auth.service;

import com.pib.ibs.auth.model.dto.IbsAdminDto;
import com.pib.ibs.auth.model.req.IbsLoginReq;
import com.pib.ibs.common.resp.IbsResultResp;

public interface IIbsAuthLoginService {
	
	IbsResultResp login(IbsLoginReq ibsLoginReq);

}
