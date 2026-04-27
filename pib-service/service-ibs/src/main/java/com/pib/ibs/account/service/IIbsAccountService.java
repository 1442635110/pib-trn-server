package com.pib.ibs.account.service;

import com.pib.ibs.account.entity.IbsAccountEntity;
import com.pib.ibs.account.model.vo.IbsAccountVO;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 银行账户信息表 服务类
 * </p>
 *
 * @author user
 * @since 2026-04-23
 */
public interface IIbsAccountService extends IService<IbsAccountEntity> {

	/**
	 * @MethodName: getAccountByUserId
	 * @Description: 通过用户ID获取账号信息
	 * @param userId
	 * @return IbsAccountEntity 账号信息
	 * @author user
	 * @date 2026年4月23日 15:28:55
	 */
	IbsAccountVO getAccountByUserId(Long userId);

	/**
	 * @MethodName: openAccount
	 * @Description: 开户
	 * @param userId
	 * @param mockCardNo
	 * @return void 返回值说明
	 * @author user
	 * @date 2026年4月27日 17:10:24
	 */
	void openAccount(Long userId, String mockCardNo);
	
	

}
