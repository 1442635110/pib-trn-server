package com.pib.ibs.auth.service.impl;

import java.util.Date;

import org.checkerframework.checker.units.qual.s;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pib.ibs.auth.constant.IbsAuthErrConstant;
import com.pib.ibs.auth.entity.IbsAdminEntity;
import com.pib.ibs.auth.mapper.IbsAdminEntityMapper;
import com.pib.ibs.auth.model.dto.IbsAdminDto;
import com.pib.ibs.auth.model.req.IbsLoginReq;
import com.pib.ibs.auth.service.IIbsAuthLoginService;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.resp.IbsResultResp;

@Service
public class IbsAuthLoginServiceImpl implements IIbsAuthLoginService{

	@Autowired
	IbsAdminEntityMapper ibsAdminEntityMapper;
	
	@Override
	public IbsResultResp login(IbsLoginReq ibsLoginReq) {
		String username = ibsLoginReq.getUsername();
		String password = ibsLoginReq.getPassword();
		//TODO: 判断数据库中是否有这个用户
		IbsAdminEntity userByUsername = getUserByUsername(username);
		
//		if (username.equals("zhangsan")) {
//			return IbsResultResp.error(IbsErrorCode.LOGIN_USER_NOT_EXIST, IbsAuthErrConstant.ADMIN_ACCOUNT_NOT_EXIST);
//		}
		
		if (null == userByUsername) {
			return IbsResultResp.error(IbsErrorCode.LOGIN_USER_NOT_EXIST, IbsAuthErrConstant.ADMIN_ACCOUNT_NOT_EXIST);
		}
		
		Integer status = userByUsername.getStatus();
		
		//TODO:判断账户是否正常
		if (status == null || status == 0) {
			return IbsResultResp.error(IbsErrorCode.LOGIN_DISABLED, IbsAuthErrConstant.ADMIN_ACCOUNT_DISABLED);
		}
		
		Date lockTime = userByUsername.getLockTime();
		boolean checkLockStatus = checkLockStatus(lockTime);
		if (checkLockStatus) {
			return IbsResultResp.error(IbsErrorCode.LOGIN_LOCKED, IbsAuthErrConstant.ADMIN_ACCOUNT_LOCKED);
		}
		
		String dbPassword = userByUsername.getPassword();
		if (!password.equals(dbPassword)) {
			Integer loginErrorCount = userByUsername.getLoginErrorCount() == null ? 0 : userByUsername.getLoginErrorCount();
			userByUsername.setLoginErrorCount(loginErrorCount + 1);
            if (loginErrorCount >= 5){
            	userByUsername.setLockTime(new Date());
            }
            ibsAdminEntityMapper.updateById(userByUsername);
            if (loginErrorCount >= 5){
                return IbsResultResp.error(IbsErrorCode.LOGIN_LOCKED, IbsAuthErrConstant.ADMIN_ACCOUNT_DISABLED, String.valueOf(48));
            }else {
                return IbsResultResp.error(IbsErrorCode.PWD_ERROR_TRY_AGEIN, IbsAuthErrConstant.ADMIN_PASSWORD_ERROR, String.valueOf(5-loginErrorCount));
            }

		}else {
			//TODO : 更新数据库，把登录错误次数清空
			return IbsResultResp.success(userByUsername);
		}
		
		
		
		
	}

	
	 private IbsAdminEntity getUserByUsername(String username) {
	        LambdaQueryWrapper<IbsAdminEntity> queryWrapper = new LambdaQueryWrapper<>();
	        queryWrapper.eq(IbsAdminEntity::getUsername, username);
	        return ibsAdminEntityMapper.selectOne(queryWrapper);
	   }
	 
	 /**
	  * 判断锁定时间跟现在是否已经超48小时
	  * @param lockTime
	  * @return
	  */
	 private boolean checkLockStatus(Date lockTime){
	        if (lockTime == null){
	            return false;
	        }
	        long currentTime = System.currentTimeMillis();
	        long lockTimeMillis = lockTime.getTime();
	        long hoursDiff = (currentTime - lockTimeMillis) / (1000 * 60 * 60);
	        return hoursDiff < 48;
	    }

	    private int getLockTimeRemaining(Date lockTime){
	        if (lockTime == null){
	            return 0;
	        }
	        long currentTime = System.currentTimeMillis();
	        long lockTimeMillis = lockTime.getTime();
	        long hoursDiff = (currentTime - lockTimeMillis) / (1000 * 60 * 60);
	        return 48-(int) hoursDiff;
	    }
}
