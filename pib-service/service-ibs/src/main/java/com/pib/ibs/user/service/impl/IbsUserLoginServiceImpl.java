package com.pib.ibs.user.service.impl;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pib.ibs.user.constant.IbsUserErrConstant;
import com.pib.ibs.user.entity.IbsUserEntity;
import com.pib.ibs.user.mapper.IbsUserEntityMapper;
import com.pib.common.core.util.SmsEncryptUtils;
import com.pib.ibs.account.entity.IbsAccountEntity;
import com.pib.ibs.account.service.IIbsAccountService;
import com.pib.ibs.auth.constant.IbsAuthErrConstant;
import com.pib.ibs.auth.model.req.IbsLoginReq;
import com.pib.ibs.user.service.impl.IbsUserLoginServiceImpl;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.resp.IbsResultResp;
import com.pib.ibs.common.utils.JwtUtil;
import com.pib.ibs.user.service.IIbsUserLoginService;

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
	
	private static Logger log = LoggerFactory.getLogger(IbsUserLoginServiceImpl.class);
	private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
	private static final Pattern ID_CARD_PATTERN = Pattern.compile("^\\d{17}([0-9]|X|x)$");
	private static final Pattern PWD_PATTERN = Pattern.compile("^(?=.*[0-9])(?=.*[a-zA-Z])[0-9a-zA-Z]{6,12}$");

    @Autowired
    IbsUserEntityMapper ibsUserEntityMapper;
    
    @Autowired
    IIbsAccountService iIbsAccountService;

    @Override
    public IbsResultResp<Map<String, Object>> login(IbsLoginReq ibsLoginReq) {
        String username = ibsLoginReq.getUsername();
        String password = ibsLoginReq.getPassword();

        if (username.isBlank() || password.isBlank()) {
        	return IbsResultResp.error(IbsErrorCode.LOGIN_EMPTY,IbsUserErrConstant.USER_ACCOUNT_AND_PASSWORD_NOT_EXIST);
        }
        
        if (!PWD_PATTERN.matcher(password).matches()) {
        	return IbsResultResp.error(IbsErrorCode.PWD_FORMAT_ERROR, IbsUserErrConstant.USER_PASSWORD_FORMAT_ERROR);
    	} 
        
        try{
            
        	IbsUserEntity userEntity = null;
        	//根据手机号去查找用户
        	if (PHONE_PATTERN.matcher(username).matches()) {
        		userEntity = getUserByPhone(username);
        	}
        	//根据身份证去查找用户
            else if  (ID_CARD_PATTERN.matcher(username).matches()) {
            	userEntity = getUserByIdCard(username);
            }
        	            
        	if (userEntity == null){
                return IbsResultResp.error(IbsErrorCode.LOGIN_USER_NOT_EXIST, IbsUserErrConstant.USER_ACCOUNT_NOT_EXIST);
            }
            //用户状态校验
            Integer status = userEntity.getStatus();
            if (status == 0 || status == null){
                return IbsResultResp.error(IbsErrorCode.LOGIN_DISABLED, IbsUserErrConstant.USER_ACCOUNT_DISABLED);
            }

            //判断账户是否已被锁定
            Date lockTime = userEntity.getLockTime();
            boolean lockStatus = checkLockStatus(lockTime);
            if (lockStatus){
                return IbsResultResp.error(IbsErrorCode.LOGIN_LOCKED, IbsUserErrConstant.USER_ACCOUNT_LOCKED,
                        String.valueOf(getLockTimeRemaining(lockTime)));
            }

            //密码校验
            if (!SmsEncryptUtils.md5(password).equals(userEntity.getPassword())){
                Integer loginErrorCount = 0;
                loginErrorCount = userEntity.getLoginErrorCount() == null ? 1 : userEntity.getLoginErrorCount() + 1;
                userEntity.setLoginErrorCount(loginErrorCount);
                if (loginErrorCount >= 3){
                	userEntity.setLockTime(new Date());
                }
                ibsUserEntityMapper.updateById(userEntity);
                if (loginErrorCount >= 3){
                    return IbsResultResp.error(IbsErrorCode.LOGIN_LOCKED, IbsUserErrConstant.USER_ACCOUNT_DISABLED, String.valueOf(24));
                }else {
                    return IbsResultResp.error(IbsErrorCode.PWD_ERROR_TRY_AGEIN, IbsUserErrConstant.USER_PASSWORD_ERROR, String.valueOf(3-loginErrorCount));
                }
            }else {
                // 登录成功
            	userEntity.setLockTime(null);
            	userEntity.setLoginErrorCount(0);
                ibsUserEntityMapper.updateById(userEntity);
                
                // 生成JWT（30分钟自动退出）
                String token = JwtUtil.createToken(userEntity.getUserId());
           
    			// 获取账号信息
                IbsAccountEntity ibsAccountEntity = iIbsAccountService.getAccountByUserId(userEntity.getUserId());
                
                Map<String, Object> result = new HashMap<>();
                result.put("token", token);                // 会话凭证
                result.put("account", ibsAccountEntity);   // 账户信息
                
                return IbsResultResp.success((result));
            }
        }catch (Exception exception){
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
        queryWrapper.eq(IbsUserEntity::getIdCard	, idCard);
        return ibsUserEntityMapper.selectOne(queryWrapper);
    }

    private boolean checkLockStatus(Date lockTime){
        if (lockTime == null){
            return false;
        }
        long currentTime = System.currentTimeMillis();
        long lockTimeMillis = lockTime.getTime();
        long hoursDiff = (currentTime - lockTimeMillis) / (1000 * 60 * 60);
        return hoursDiff < 24;
    }

    private int getLockTimeRemaining(Date lockTime){
        if (lockTime == null){
            return 0;
        }
        long currentTime = System.currentTimeMillis();
        long lockTimeMillis = lockTime.getTime();
        long hoursDiff = (currentTime - lockTimeMillis) / (1000 * 60 * 60);
        return 24-(int) hoursDiff;
    }


	@Override
	public IbsResultResp<String> logout() {
		return IbsResultResp.success("退出成功");
	}
}
