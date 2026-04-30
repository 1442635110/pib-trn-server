package com.pib.ibs.user.service.impl;

import com.pib.ibs.common.constant.IbsConstant;
import com.pib.ibs.user.entity.IbsAccountEntity;
import com.pib.ibs.user.mapper.IbsAccountEntityMapper;
import com.pib.ibs.user.model.vo.IbsAccountVo;
import com.pib.ibs.user.service.IIbsAccountService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.math.BigDecimal;
import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * <p>
 * 银行账户信息表 服务实现类
 * </p>
 *
 * @author user
 * @since 2026-04-23
 */
@Service
public class IbsAccountServiceImpl extends ServiceImpl<IbsAccountEntityMapper, IbsAccountEntity>
		implements IIbsAccountService {

	private final static Logger log = LoggerFactory.getLogger(IbsAccountServiceImpl.class);

	@Autowired
	IbsAccountEntityMapper ibsAccountEntityMapper;

	@Override
	public IbsAccountVo getAccountByUserId(Long userId) {
		LambdaQueryWrapper<IbsAccountEntity> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.eq(IbsAccountEntity::getUserId, userId);
		IbsAccountEntity entity = ibsAccountEntityMapper.selectOne(queryWrapper);

		if (entity == null) {
			return null;
		}

		IbsAccountVo vo = new IbsAccountVo();
		BeanUtils.copyProperties(entity, vo);
		return vo;

	}

	@Override
	@Transactional(propagation = Propagation.REQUIRED)
	public IbsAccountVo openAccount(Long userId, Integer accountType) {

		log.info("开始为用户 userId={} 开立银行账户，卡号={}", userId, IbsConstant.mockCardNo);

		IbsAccountEntity account = new IbsAccountEntity();
		account.setUserId(userId);
		account.setCardNumber(IbsConstant.mockCardNo);
		account.setAccountType(accountType);
		account.setBalance(BigDecimal.ZERO);
		account.setStatus(IbsConstant.STATUS_1);
		account.setCreatedTime(new Date());

		ibsAccountEntityMapper.insert(account);

		IbsAccountVo ibsAccountVo = new IbsAccountVo();
		BeanUtils.copyProperties(account, ibsAccountVo);
		ibsAccountVo.setAccountstatus(account.getStatus());

		// 人为制作异常
		// int a = 1/0;

		log.info("用户 userId={} 开户成功，账户号={}", userId, account.getAccountId());

		return ibsAccountVo;

	}
}
