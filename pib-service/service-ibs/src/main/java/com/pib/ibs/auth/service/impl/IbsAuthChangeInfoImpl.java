package com.pib.ibs.auth.service.impl;

import java.beans.Transient;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties.Admin;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.pib.ibs.auth.constant.IbsAuthErrConstant;
import com.pib.ibs.auth.constant.IbsConstant;
import com.pib.ibs.auth.entity.IbsAccountEntity;
import com.pib.ibs.auth.entity.IbsAdminEntity;
import com.pib.ibs.auth.mapper.IbsAccountEntityMapper;
import com.pib.ibs.auth.mapper.IbsAdminEntityMapper;
import com.pib.ibs.auth.model.dto.IbsAdminChangeInfoDto;
import com.pib.ibs.auth.model.dto.IbsAdminDto;
import com.pib.ibs.auth.service.IIbsAuthChangeInfoService;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.resp.IbsResultResp;


@Service
public class IbsAuthChangeInfoImpl implements IIbsAuthChangeInfoService{
	
	@Autowired
	IbsAdminEntityMapper ibsAdminEntityMapper;
	
	@Autowired
	IbsAccountEntityMapper ibsAccountEntityMapper;
		

	// 修改密码
	@Override
	public IbsResultResp changePassword (IbsAdminChangeInfoDto dto) {
		// 是否登录
		IbsAdminEntity admin = ibsAdminEntityMapper.selectById(dto.getAdminId());
		if (null == admin) {
			return IbsResultResp.error(IbsErrorCode.LOGIN_USER_NOT_EXIST, IbsAuthErrConstant.ADMIN_ACCOUNT_NOT_EXIST);
		}
		if(admin.getStatus() != IbsConstant.STATUS_1) {
			return IbsResultResp.error(IbsErrorCode.AUTH_REQUIRE, IbsAuthErrConstant.NO_LOGIN);
		}
		if(!StringUtils.equals(admin.getPassword(), dto.getOldPassword())) {
			return IbsResultResp.error(IbsErrorCode.PWD_ERROR, IbsAuthErrConstant.ADMIN_PASSWORD_ERROR);
		}
		
		// 修改密码
		IbsAdminEntity adminUpdatEntity = new IbsAdminEntity();
		adminUpdatEntity.setPassword(dto.getNewPassword());
		
		UpdateWrapper<IbsAdminEntity> adminWrapper = new UpdateWrapper<>();	
		adminWrapper.eq("admin_id", dto.getAdminId());
		ibsAdminEntityMapper.update(adminUpdatEntity, adminWrapper);
		
		return  IbsResultResp.success();
		
		
		
	}
	
	

	

	// 同时修改admin和account 状态
	@Override
	@Transactional(propagation = Propagation.REQUIRED)
	public IbsResultResp changeUserStatus(IbsAdminChangeInfoDto dto) {
		
		// 更新用户信息
		IbsAdminEntity updateAdmin = new  IbsAdminEntity();
		updateAdmin.setStatus(dto.getStatus());
			
		UpdateWrapper<IbsAdminEntity> adminWrapper =	new UpdateWrapper<>();
		adminWrapper.eq("admin_id", dto.getAdminId());
		ibsAdminEntityMapper.update(updateAdmin, adminWrapper);
			
		// 人为制作异常
//		int a = 1/0;
						
		// 更新账号信息
		IbsAccountEntity updateAccount =  new IbsAccountEntity();
		updateAccount.setStatus(dto.getStatus());
				
		UpdateWrapper<IbsAccountEntity> accountWrapper = new UpdateWrapper<>();
		accountWrapper.eq("userId", dto.getAdminId());
		ibsAccountEntityMapper.update(updateAccount, accountWrapper);
	
				
		return IbsResultResp.success();
	}





	// 退出登录
	@Override
	@Transactional(propagation = Propagation.REQUIRED)
	public IbsResultResp logout(IbsAdminChangeInfoDto dto) {
		// 是否存在/登录
		IbsAdminEntity admin = ibsAdminEntityMapper.selectById(dto.getAdminId());
		if (null == admin) {
			return IbsResultResp.error(IbsErrorCode.LOGIN_USER_NOT_EXIST, IbsAuthErrConstant.ADMIN_ACCOUNT_NOT_EXIST);
		}
		if(admin.getStatus() != IbsConstant.STATUS_1) {
			return IbsResultResp.error(IbsErrorCode.AUTH_REQUIRE, IbsAuthErrConstant.NO_LOGIN);
		}
		if(!StringUtils.equals(admin.getPassword(), dto.getOldPassword())) {
			return IbsResultResp.error(IbsErrorCode.PWD_ERROR, IbsAuthErrConstant.ADMIN_PASSWORD_ERROR);
		}
				
		// 修改状态
		IbsAdminEntity adminUpdatEntity = new IbsAdminEntity();
		adminUpdatEntity.setPassword(dto.getNewPassword());
				
		UpdateWrapper<IbsAdminEntity> adminWrapper = new UpdateWrapper<>();	
		adminWrapper.eq("admin_id", dto.getAdminId());
		ibsAdminEntityMapper.update(adminUpdatEntity, adminWrapper);
				
		return  IbsResultResp.success();
	}
	
	

}
