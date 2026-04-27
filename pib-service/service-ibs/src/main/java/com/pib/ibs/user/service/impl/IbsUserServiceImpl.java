package com.pib.ibs.user.service.impl;

import java.util.Date;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pib.ibs.user.service.IIbsUserService;
import com.pib.ibs.account.service.IIbsAccountService;
import com.pib.ibs.account.service.impl.IbsAccountServiceImpl;
import com.pib.ibs.common.resp.IbsResultResp;
import com.pib.ibs.user.entity.IbsUserEntity;
import com.pib.ibs.user.mapper.IbsUserEntityMapper;

/**
 * @ClassName: IbsUserServiceimpl
 * @Description: 类功能说明
 * @author user
 * @date 2026年4月27日 16:57:13
 * @version 1.0
 */
@Service
public class IbsUserServiceImpl extends ServiceImpl<IbsUserEntityMapper, IbsUserEntity> implements IIbsUserService {

	@Autowired
	IbsUserEntityMapper ibsUserEntityMapper;

	@Autowired
	IIbsAccountService ibsAccountService;

	@Override
	@Transactional(propagation = Propagation.REQUIRED)
	public IbsResultResp<Long> registerUser(IbsUserEntity user) {

		user.setCreatedTime(new Date());
		user.setUpdatedTime(new Date());
		user.setStatus(1); // 正常
		user.setLoginErrorCount(0);
		ibsUserEntityMapper.insert(user);
		Long userId = user.getUserId();

		// 生成一个模拟的16位银行卡号
		String mockCardNo = "622848" + UUID.randomUUID().toString().replaceAll("\\D", "").substring(0, 10);
		ibsAccountService.openAccount(userId, mockCardNo);

		return IbsResultResp.success(userId);
	}

}
