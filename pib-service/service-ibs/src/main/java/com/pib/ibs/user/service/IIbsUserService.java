package com.pib.ibs.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pib.ibs.common.resp.IbsResultResp;
import com.pib.ibs.user.entity.IbsTransferLimitConfigEntity;
import com.pib.ibs.user.entity.IbsUserEntity;
import com.pib.ibs.user.model.dto.IbsTransferLimitConfigDto;
import com.pib.ibs.user.model.req.IbsTransferLimitQueryReq;
import com.pib.ibs.user.model.req.IbsUserRegisterReq;
import com.pib.ibs.user.model.req.IbsUserinfoReq;
import com.pib.ibs.user.model.vo.IbsUserAccountVo;
import com.pib.ibs.user.model.vo.IbsUserinfoVo;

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

	/**
	 * @MethodName: selectById
	 * @Description: 通过userId查询用户详情
	 * @param userId
	 * @return IbsResultResp<IbsUserAccountVo> 返回用户信息
	 * @author user
	 * @date 2026年5月8日 15:41:33
	 */
	IbsResultResp<IbsUserinfoVo> selectById(Long userId);

	/**
	 * @MethodName: queryPage
	 * @Description: 查询用户列表
	 * @param query
	 * @return IbsResultResp<Page<IbsUserinfoVo>> 返回用户列表
	 * @author user
	 * @date 2026年5月8日 15:52:08
	 */
	IbsResultResp<Page<IbsUserinfoVo>> queryPage(IbsUserinfoReq query);

	/**
	 * @MethodName: selectByUsername
	 * @Description: 通过用户名查询用户信息
	 * @param username
	 * @return
	 * @return IbsUserinfoVo 返回用户信息
	 * @author user
	 * @date 2026年5月9日 12:20:17
	 */
	IbsResultResp<IbsUserinfoVo> selectByUsername(String username);

}
