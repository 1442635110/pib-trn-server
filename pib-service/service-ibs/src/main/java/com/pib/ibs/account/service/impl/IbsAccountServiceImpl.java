package com.pib.ibs.account.service.impl;

import com.pib.ibs.account.entity.IbsAccountEntity;
import com.pib.ibs.account.mapper.IbsAccountEntityMapper;
import com.pib.ibs.account.service.IIbsAccountService;
import com.pib.ibs.user.service.impl.IbsUserLoginServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 银行账户信息表 服务实现类
 * </p>
 *
 * @author user
 * @since 2026-04-23
 */
@Service
public class IbsAccountServiceImpl extends ServiceImpl<IbsAccountEntityMapper, IbsAccountEntity> implements IIbsAccountService {

	private static Logger log = LoggerFactory.getLogger(IbsAccountServiceImpl.class);

    @Autowired
    IbsAccountEntityMapper ibsAccountEntityMapper;

	 @Override
	 public IbsAccountEntity getAccountByUserId(Long userId) {
		 LambdaQueryWrapper<IbsAccountEntity> queryWrapper = new LambdaQueryWrapper<>();
	        queryWrapper.eq(IbsAccountEntity::getUserId, userId);
	        return ibsAccountEntityMapper.selectOne(queryWrapper);
	 }
}
