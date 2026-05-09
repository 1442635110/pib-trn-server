package com.pib.ibs.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pib.ibs.auth.entity.IbsAdminEntity;
import com.pib.ibs.auth.mapper.IbsAdminEntityMapper;
import com.pib.ibs.auth.model.req.IbsLoginReq;
import com.pib.ibs.auth.service.IIbsLoginService;
import com.pib.ibs.common.constant.IbsAuthErrConstant;
import com.pib.ibs.common.constant.IbsAuthLoginConstant;
import com.pib.ibs.common.constant.IbsConstant;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.resp.IbsResultResp;
import com.pib.ibs.common.util.JwtUtil;
import com.pib.ibs.user.entity.IbsAccountEntity;
import com.pib.ibs.user.entity.IbsUserEntity;
import com.pib.ibs.user.mapper.IbsAccountEntityMapper;
import com.pib.ibs.user.mapper.IbsUserEntityMapper;
import com.pib.ibs.user.model.dto.IbsUserChangeInfoDto;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Objects;
import java.util.Set;

@Service
public class IbsAdminLoginServiceImpl implements IIbsLoginService {

	private final static Logger log = LoggerFactory.getLogger(IbsAdminLoginServiceImpl.class);

	@Autowired
	IbsAdminEntityMapper ibsAdminEntityMapper;

	@Autowired
	IbsUserEntityMapper ibsUserEntityMapper;

	@Autowired
	IbsAccountEntityMapper ibsAccountEntityMapper;

	@Override
	public IbsResultResp<String> login(IbsLoginReq ibsLoginReq) {

		String username = ibsLoginReq.getUsername();
		String password = ibsLoginReq.getPassword();

		try {
			// 根据用户名去查找用户
			IbsAdminEntity adminEntity = getUserByUsername(username);

			if (adminEntity == null) {
				return IbsResultResp.error(IbsErrorCode.LOGIN_USER_NOT_EXIST,
						IbsAuthErrConstant.ADMIN_ACCOUNT_NOT_EXIST);
			}

			// 用户状态校验
			Integer status = adminEntity.getStatus();
			if (IbsConstant.STATUS_0.equals(status)) {
				return IbsResultResp.error(IbsErrorCode.LOGIN_DISABLED, IbsAuthErrConstant.ADMIN_ACCOUNT_DISABLED);
			}

			// 判断账户是否已被锁定
			Date lockTime = adminEntity.getLockTime();
			boolean lockStatus = checkLockStatus(lockTime);
			if (lockStatus) {
				return IbsResultResp.error(IbsErrorCode.LOGIN_LOCKED, IbsAuthErrConstant.ADMIN_ACCOUNT_LOCKED,
						String.valueOf(getLockTimeRemaining(lockTime)));
			}

			// 密码校验
			if (!BCrypt.checkpw(password, adminEntity.getPassword())) {
				Integer loginErrorCount = adminEntity.getLoginErrorCount() == null ? 0
						: adminEntity.getLoginErrorCount() + 1;
				adminEntity.setLoginErrorCount(loginErrorCount);
				if (loginErrorCount >= IbsAuthLoginConstant.ADMIN_PWD_ERROR_MAX_COUNT) {
					adminEntity.setLockTime(new Date());
				}
				ibsAdminEntityMapper.updateById(adminEntity);
				if (loginErrorCount >= IbsAuthLoginConstant.ADMIN_PWD_ERROR_MAX_COUNT) {
					return IbsResultResp.error(IbsErrorCode.LOGIN_LOCKED, IbsAuthErrConstant.ADMIN_ACCOUNT_LOCKED,
							String.valueOf(IbsAuthLoginConstant.ADMIN_LOCK_HOUR));
				} else {
					return IbsResultResp.error(IbsErrorCode.PWD_ERROR_TRY_AGAIN,
							IbsAuthErrConstant.ADMIN_PASSWORD_ERROR,
							String.valueOf(IbsAuthLoginConstant.ADMIN_PWD_ERROR_MAX_COUNT - loginErrorCount));
				}
			} else {
				adminEntity.setLockTime(null);
				adminEntity.setLoginErrorCount(0);
				ibsAdminEntityMapper.updateById(adminEntity);
				String token = JwtUtil.createToken(adminEntity.getAdminId(), IbsConstant.TYPE_ADMIN, adminEntity.getUsername());
				return IbsResultResp.success(token);
			}
		} catch (Exception exception) {
			log.warn("登录异常", exception);
			return IbsResultResp.error(IbsErrorCode.SERVER_ERROR, IbsAuthErrConstant.SYS_ERROR);
		}
	}

	private IbsAdminEntity getUserByUsername(String username) {
		LambdaQueryWrapper<IbsAdminEntity> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.eq(IbsAdminEntity::getUsername, username);
		return ibsAdminEntityMapper.selectOne(queryWrapper);
	}

	private boolean checkLockStatus(Date lockTime) {
		if (lockTime == null) {
			return false;
		}
		long currentTime = System.currentTimeMillis();
		long lockTimeMillis = lockTime.getTime();
		long hoursDiff = (currentTime - lockTimeMillis) / IbsAuthLoginConstant.ONE_HOUR_MILLIS;
		return hoursDiff < IbsAuthLoginConstant.ADMIN_LOCK_HOUR;
	}

	private int getLockTimeRemaining(Date lockTime) {
		if (lockTime == null) {
			return 0;
		}
		long currentTime = System.currentTimeMillis();
		long lockTimeMillis = lockTime.getTime();
		long hoursDiff = (currentTime - lockTimeMillis) / IbsAuthLoginConstant.ONE_HOUR_MILLIS;
		return IbsAuthLoginConstant.ADMIN_LOCK_HOUR - (int) hoursDiff;
	}

	@Override
	public IbsResultResp<String> logout() {
		return IbsResultResp.success(IbsConstant.MSG_LOGOUT_SUCCESS);
	}

	@Override
	@Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
	public IbsResultResp<String> updateUserStatus(IbsUserChangeInfoDto dto) {

		IbsUserEntity ibsUserEntity;

		IbsAccountEntity ibsAccountEntity;

		// 根据用户id去查找用户
		if (Objects.isNull(dto.getUserId())) {
			return IbsResultResp.error(IbsErrorCode.USER_ID_NOT_EXIST,
					IbsAuthErrConstant.USER_ACCOUNT_AND_PASSWORD_NOT_EXIST);
		}
		
		if (!Set.of(IbsConstant.STATUS_0, IbsConstant.STATUS_1).contains(dto.getStatus())) {
			return IbsResultResp.error(IbsErrorCode.STATUS_ABNORMAL, IbsAuthErrConstant.USER_STATUS_NOT_EXIST);
		}

		ibsUserEntity = getUserByUserId(dto.getUserId());
		ibsAccountEntity = getAccountByUserId(dto.getUserId());

		if (ibsUserEntity == null) {
			return IbsResultResp.error(IbsErrorCode.LOGIN_USER_NOT_EXIST, IbsAuthErrConstant.USER_ACCOUNT_NOT_EXIST);
		}

		if (ibsAccountEntity == null) {
			return IbsResultResp.error(IbsErrorCode.ACCOUNT_NO_DATA, IbsAuthErrConstant.USER_BANKACCOUNT_NOT_EXIST);
		}

		ibsUserEntity.setStatus(dto.getStatus());
		ibsUserEntity.setLockTime(null);
		ibsUserEntity.setLoginErrorCount(0);
		ibsAccountEntity.setStatus(dto.getStatus());

		ibsUserEntityMapper.updateById(ibsUserEntity);

		ibsAccountEntityMapper.updateById(ibsAccountEntity);
		return IbsResultResp.success(IbsConstant.MSG_CHANGE_STATUS_SUCCESS);
		
	}

	private IbsUserEntity getUserByUserId(Long userId) {
		LambdaQueryWrapper<IbsUserEntity> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.eq(IbsUserEntity::getUserId, userId);
		return ibsUserEntityMapper.selectOne(queryWrapper);
	}

	private IbsAccountEntity getAccountByUserId(Long userId) {
		LambdaQueryWrapper<IbsAccountEntity> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.eq(IbsAccountEntity::getUserId, userId);
		return ibsAccountEntityMapper.selectOne(queryWrapper);
	}
}
