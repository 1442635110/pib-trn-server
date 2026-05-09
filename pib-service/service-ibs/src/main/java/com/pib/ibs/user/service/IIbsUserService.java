package com.pib.ibs.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pib.ibs.common.resp.IbsResultResp;
import com.pib.ibs.user.entity.IbsUserEntity;
import com.pib.ibs.user.model.req.IbsUserRegisterReq;
import com.pib.ibs.user.model.vo.IbsUserAccountVo;

/**
 * @ClassName: IIbsUserService
 * @Description: 用户信息表
 * @author user
 * @date 2026年4月27日 16:56:58
 * @version 1.0
 */
public interface IIbsUserService extends IService<IbsUserEntity> {

	/**
	 * @MethodName: registerUser
	 * @Description: 注册用户
	 * @param user
	 * @return Long 返回值说明
	 * @author user
	 * @date 2026年4月27日 16:58:13
	 */
	IbsResultResp<IbsUserAccountVo> registerUser(IbsUserRegisterReq user);

}
