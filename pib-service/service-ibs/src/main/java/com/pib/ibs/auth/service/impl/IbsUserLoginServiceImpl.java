package com.pib.ibs.auth.service.impl;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pib.ibs.auth.constant.IbsAuthErrConstant;
import com.pib.ibs.auth.constant.IbsAuthLoginConstant;
import com.pib.ibs.user.constant.IbsUserStatusConstant;
import com.pib.ibs.user.entity.IbsUserEntity;
import com.pib.ibs.user.mapper.IbsUserEntityMapper;
import com.pib.common.core.util.SmsEncryptUtils;
import com.pib.ibs.account.model.vo.IbsAccountVO;
import com.pib.ibs.account.service.IIbsAccountService;
import com.pib.ibs.auth.model.req.IbsLoginReq;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.resp.IbsResultResp;
import com.pib.ibs.common.utils.JwtUtil;
import com.pib.ibs.auth.service.IIbsUserLoginService;

/**
 * <p>
 * 用户信息表 服务实现类
 * </p>
 *
 * @useror user
 * @since 2026-04-23
 */
@Service
public class IbsUserLoginServiceImpl extends ServiceImpl<IbsUserEntityMapper, IbsUserEntity>
		implements IIbsUserLoginService {

	private static final Logger log = LoggerFactory.getLogger(IbsUserLoginServiceImpl.class);

	@Autowired
	IbsUserEntityMapper ibsUserEntityMapper;

	@Autowired
	IIbsAccountService iIbsAccountService;

	@Override
	public IbsResultResp<Map<String, Object>> login(IbsLoginReq ibsLoginReq) {
		String username = ibsLoginReq.getUsername();
		String password = ibsLoginReq.getPassword();

		if (username.isBlank() || password.isBlank()) {
			return IbsResultResp.error(IbsErrorCode.LOGIN_EMPTY,
					IbsAuthErrConstant.USER_ACCOUNT_AND_PASSWORD_NOT_EXIST);
		}

		if (!IbsAuthLoginConstant.PWD_PATTERN.matcher(password).matches()) {
			return IbsResultResp.error(IbsErrorCode.PWD_FORMAT_ERROR, IbsAuthErrConstant.USER_PASSWORD_FORMAT_ERROR);
		}

		try {

			IbsUserEntity userEntity = null;
			// 根据手机号去查找用户
			if (IbsAuthLoginConstant.PHONE_PATTERN.matcher(username).matches()) {
				userEntity = getUserByPhone(username);
			}
			// 根据身份证去查找用户
			else if (IbsAuthLoginConstant.ID_CARD_PATTERN.matcher(username).matches()) {
				userEntity = getUserByIdCard(username);
			}

			if (userEntity == null) {
				return IbsResultResp.error(IbsErrorCode.LOGIN_USER_NOT_EXIST,
						IbsAuthErrConstant.USER_ACCOUNT_NOT_EXIST);
			}
			// 用户状态校验
			Integer status = userEntity.getStatus();
			if (IbsUserStatusConstant.USER_ACCOUNT_STATUS_DISABLE.equals(status) || status == null) {
				return IbsResultResp.error(IbsErrorCode.LOGIN_DISABLED, IbsAuthErrConstant.USER_ACCOUNT_DISABLED);
			}

			// 判断账户是否已被锁定
			Date lockTime = userEntity.getLockTime();
			boolean lockStatus = checkLockStatus(lockTime);
			if (lockStatus) {
				return IbsResultResp.error(IbsErrorCode.LOGIN_LOCKED, IbsAuthErrConstant.USER_ACCOUNT_LOCKED,
						String.valueOf(getLockTimeRemaining(lockTime)));
			}

			// 密码校验
			if (!SmsEncryptUtils.md5(password).equals(userEntity.getPassword())) {
				Integer loginErrorCount = 0;
				loginErrorCount = userEntity.getLoginErrorCount() == null ? 1 : userEntity.getLoginErrorCount() + 1;
				userEntity.setLoginErrorCount(loginErrorCount);
				if (loginErrorCount >= IbsAuthLoginConstant.PWD_ERROR_MAX_COUNT) {
					userEntity.setLockTime(new Date());
				}
				ibsUserEntityMapper.updateById(userEntity);
				if (loginErrorCount >= IbsAuthLoginConstant.PWD_ERROR_MAX_COUNT) {
					return IbsResultResp.error(IbsErrorCode.LOGIN_LOCKED, IbsAuthErrConstant.USER_ACCOUNT_LOCKED,
							String.valueOf(IbsAuthLoginConstant.LOCK_HOUR));
				} else {
					return IbsResultResp.error(IbsErrorCode.PWD_ERROR_TRY_AGEIN, IbsAuthErrConstant.USER_PASSWORD_ERROR,
							String.valueOf(IbsAuthLoginConstant.PWD_ERROR_MAX_COUNT - loginErrorCount));
				}
			} else {
				// 登录成功
				userEntity.setLockTime(null);
				userEntity.setLoginErrorCount(IbsAuthLoginConstant.LOGIN_ERROR_COUNT_RESET);
				ibsUserEntityMapper.updateById(userEntity);

				// 生成JWT（30分钟自动退出）
				String token = JwtUtil.createToken(userEntity.getUserId());

				// 获取账号信息
				IbsAccountVO ibsAccountVO = iIbsAccountService.getAccountByUserId(userEntity.getUserId());

				Map<String, Object> result = new HashMap<>();

				result.put("token", token);
				result.put("account", ibsAccountVO);

				return IbsResultResp.success((result));
			}
		} catch (Exception exception) {
			log.warn("登录异常", exception);
			return IbsResultResp.error(IbsErrorCode.SERVER_ERROR, IbsAuthErrConstant.SYS_ERROR);
		}
	}

	private IbsUserEntity getUserByPhone(String phone) {
		LambdaQueryWrapper<IbsUserEntity> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.eq(IbsUserEntity::getPhone, phone);
		return ibsUserEntityMapper.selectOne(queryWrapper);
	}

	private IbsUserEntity getUserByIdCard(String idCard) {
		LambdaQueryWrapper<IbsUserEntity> queryWrapper = new LambdaQueryWrapper<>();
		queryWrapper.eq(IbsUserEntity::getIdCard, idCard);
		return ibsUserEntityMapper.selectOne(queryWrapper);
	}

	private boolean checkLockStatus(Date lockTime) {
		if (lockTime == null) {
			return false;
		}
		long currentTime = System.currentTimeMillis();
		long lockTimeMillis = lockTime.getTime();
		long hoursDiff = (currentTime - lockTimeMillis) / IbsAuthLoginConstant.ONE_HOUR_MILLIS;
		return hoursDiff < IbsAuthLoginConstant.LOCK_HOUR;
	}

	private int getLockTimeRemaining(Date lockTime) {
		if (lockTime == null) {
			return 0;
		}
		long currentTime = System.currentTimeMillis();
		long lockTimeMillis = lockTime.getTime();
		long hoursDiff = (currentTime - lockTimeMillis) / IbsAuthLoginConstant.ONE_HOUR_MILLIS;
		return IbsAuthLoginConstant.LOCK_HOUR - (int) hoursDiff;
	}

	@Override
	public IbsResultResp<String> logout(String token) {
		return IbsResultResp.success("退出成功");
	}
}
