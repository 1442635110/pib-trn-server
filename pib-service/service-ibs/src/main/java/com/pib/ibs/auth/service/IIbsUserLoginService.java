package com.pib.ibs.auth.service;

import java.util.Map;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pib.ibs.account.entity.IbsAccountEntity;
import com.pib.ibs.auth.model.req.IbsLoginReq;
import com.pib.ibs.common.resp.IbsResultResp;
import com.pib.ibs.user.entity.IbsUserEntity;

/**
 * <p>
 * 用户信息表 服务类
 * </p>
 *
 * @author user
 * @since 2026-04-23
 */
public interface IIbsUserLoginService extends IService<IbsUserEntity> {

	/**
	 * @MethodName: login
	 * @Description: 用户登录功能
	 * @param ibsLoginReq 登录请求
	 * @return IbsResultResp 返回登录结果
	 * @author user
	 * @date 2026年4月23日 11:19:11
	 */
	IbsResultResp<Map<String, Object>> login(IbsLoginReq ibsLoginReq);

	/**
	 * @MethodName: logout
	 * @Description: 用户登出功能
	 * @return IbsResultResp<String> 返回登出结果
	 * @author user
	 * @date 2026年4月23日 16:24:15
	 */
	IbsResultResp<String> logout(String token);

}
