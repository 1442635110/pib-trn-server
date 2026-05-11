package com.pib.ibs.auth.service;

import com.pib.ibs.auth.model.req.IbsLoginReq;
import com.pib.ibs.common.resp.IbsResultResp;
import com.pib.ibs.user.model.dto.IbsUserChangeInfoDto;

public interface IIbsLoginService {


	IbsResultResp<String> login(IbsLoginReq ibsLoginReq);

	/**
	 * @MethodName: logout
	 * @Description: 用户登出
	 * @return IbsResultResp<String>
	 * @author user
	 * @date 2026年4月28日 09:11:32
	 */
	IbsResultResp<String> logout();

	/**
	 * @MethodName: updateUserStatus
	 * @Description: 修改用户账号状态
	 * @param dto
	 * @return IbsResultResp
	 * @author user
	 * @date 2026年4月28日 10:57:35
	 */
	IbsResultResp<String> updateUserStatus(IbsUserChangeInfoDto dto);

}
