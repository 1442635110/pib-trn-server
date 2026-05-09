package com.pib.ibs.user.service.impl;

import java.util.Date;
import java.util.UUID;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.mindrot.jbcrypt.BCrypt;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pib.ibs.user.service.IIbsAccountService;
import com.pib.ibs.user.service.IIbsUserService;
import com.pib.ibs.common.constant.IbsAuthErrConstant;
import com.pib.ibs.common.constant.IbsConstant;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.resp.IbsResultResp;
import com.pib.ibs.user.entity.IbsUserEntity;
import com.pib.ibs.user.mapper.IbsUserEntityMapper;
import com.pib.ibs.user.model.req.IbsUserRegisterReq;
import com.pib.ibs.user.model.vo.IbsAccountVo;
import com.pib.ibs.user.model.vo.IbsUserAccountVo;

/**
 * @ClassName: IbsUserServiceImpl
 * @Description: 用户功能实现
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
	public IbsResultResp<IbsUserAccountVo> registerUser(IbsUserRegisterReq userDto) {

		IbsUserEntity user = new IbsUserEntity();

		BeanUtils.copyProperties(userDto, user);

		// BCrypt加密
		String rawPassword = userDto.getPassword();
		String encodedPassword = BCrypt.hashpw(rawPassword, BCrypt.gensalt());
		user.setPassword(encodedPassword);

		user.setCreatedTime(new Date());
		user.setUpdatedTime(new Date());
		user.setStatus(IbsConstant.STATUS_1);
		user.setLoginErrorCount(0);
		user.setLockTime(null);

		ibsUserEntityMapper.insert(user);
		Long userId = user.getUserId();



		IbsAccountVo account = new IbsAccountVo();

//	    int a = 1 / 0; 

		account = ibsAccountService.openAccount(userId, userDto.getAccountType());

		IbsUserAccountVo userAccountVo = new IbsUserAccountVo();
		BeanUtils.copyProperties(account, userAccountVo);
		BeanUtils.copyProperties(user, userAccountVo);

		return IbsResultResp.success(userAccountVo);
	}

}
