package com.pib.ibs.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pib.ibs.auth.constant.IbsAuthErrConstant;
import com.pib.ibs.auth.entity.IbsAdminEntity;
import com.pib.ibs.auth.mapper.IbsAdminEntityMapper;
import com.pib.ibs.auth.model.req.IbsLoginReq;
import com.pib.ibs.auth.service.IIbsLoginService;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.resp.IbsResultResp;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class IbsLoginServiceImpl implements IIbsLoginService {
	
	private static Logger log = LoggerFactory.getLogger(IbsLoginServiceImpl.class);

    @Autowired
    IbsAdminEntityMapper ibsAdminEntityMapper;

    @Override
    public IbsResultResp<String> login(IbsLoginReq ibsLoginReq) {
        String username = ibsLoginReq.getUsername();
        String password = ibsLoginReq.getPassword();

        try{
            //根据用户名去查找用户
            IbsAdminEntity adminEntity = getUserByUsername(username);
            if (adminEntity == null){
                return IbsResultResp.error(IbsErrorCode.LOGIN_USER_NOT_EXIST, IbsAuthErrConstant.ADMIN_ACCOUNT_NOT_EXIST);
            }

            //用户状态校验
            Integer status = adminEntity.getStatus();
            if (status == 0){
                return IbsResultResp.error(IbsErrorCode.LOGIN_DISABLED, IbsAuthErrConstant.ADMIN_ACCOUNT_DISABLED);
            }

            //判断账户是否已被锁定
            Date lockTime = adminEntity.getLockTime();
            boolean lockStatus = checkLockStatus(lockTime);
            if (lockStatus){
                return IbsResultResp.error(IbsErrorCode.LOGIN_LOCKED, IbsAuthErrConstant.ADMIN_ACCOUNT_LOCKED,
                        String.valueOf(getLockTimeRemaining(lockTime)));
            }

            //密码校验
            if (!password.equals(adminEntity.getPassword())){
                Integer loginErrorCount = adminEntity.getLoginErrorCount() == null ? 0 : adminEntity.getLoginErrorCount();
                adminEntity.setLoginErrorCount(loginErrorCount + 1);
                if (loginErrorCount >= 5){
                    adminEntity.setLockTime(new Date());
                }
                ibsAdminEntityMapper.updateById(adminEntity);
                if (loginErrorCount >= 5){
                    return IbsResultResp.error(IbsErrorCode.LOGIN_LOCKED, IbsAuthErrConstant.ADMIN_ACCOUNT_DISABLED, String.valueOf(48));
                }else {
                    return IbsResultResp.error(IbsErrorCode.PWD_ERROR_TRY_AGEIN, IbsAuthErrConstant.ADMIN_PASSWORD_ERROR, String.valueOf(5-loginErrorCount));
                }
            }else {
                adminEntity.setLockTime(null);
                adminEntity.setLoginErrorCount(0);
                ibsAdminEntityMapper.updateById(adminEntity);
                return IbsResultResp.success();
            }
        }catch (Exception exception){
            log.warn("登录异常", exception);
            return IbsResultResp.error(IbsErrorCode.SERVER_ERROR, IbsAuthErrConstant.SYS_ERROR);
        }
    }


    private IbsAdminEntity getUserByUsername(String username) {
        LambdaQueryWrapper<IbsAdminEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(IbsAdminEntity::getUsername, username);
        return ibsAdminEntityMapper.selectOne(queryWrapper);
    }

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
