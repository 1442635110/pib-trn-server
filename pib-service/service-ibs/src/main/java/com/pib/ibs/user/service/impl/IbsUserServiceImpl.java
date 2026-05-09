package com.pib.ibs.user.service.impl;

import java.util.List;
import java.util.Date;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.apache.commons.lang3.StringUtils;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pib.ibs.user.service.IIbsAccountService;
import com.pib.ibs.user.service.IIbsUserService;
import com.pib.common.core.util.SmsDesensitizedUtil;
import com.pib.ibs.auth.service.impl.IbsAdminLoginServiceImpl;
import com.pib.ibs.common.constant.IbsAuthErrConstant;
import com.pib.ibs.common.constant.IbsConstant;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.resp.IbsResultResp;
import com.pib.ibs.common.util.UserContext;
import com.pib.ibs.user.entity.IbsAccountEntity;
import com.pib.ibs.user.entity.IbsUserEntity;
import com.pib.ibs.user.mapper.IbsAccountEntityMapper;
import com.pib.ibs.user.mapper.IbsUserEntityMapper;
import com.pib.ibs.user.model.dto.IbsAccountDto;
import com.pib.ibs.user.model.req.IbsUserRegisterReq;
import com.pib.ibs.user.model.req.IbsUserinfoReq;
import com.pib.ibs.user.model.vo.IbsAccountVo;
import com.pib.ibs.user.model.vo.IbsUserAccountVo;
import com.pib.ibs.user.model.vo.IbsUserinfoVo;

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

	@Autowired
	IbsAccountEntityMapper ibsAccountEntityMapper;

	private final static Logger log = LoggerFactory.getLogger(IbsUserServiceImpl.class);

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

	@Override
	public IbsResultResp<IbsUserinfoVo> selectById(Long userId) {

		LambdaQueryWrapper<IbsUserEntity> userQuery = new LambdaQueryWrapper<>();
		userQuery.eq(IbsUserEntity::getUserId, userId);
		IbsUserEntity user = ibsUserEntityMapper.selectOne(userQuery);
		if (user == null) {
			return IbsResultResp.error(IbsErrorCode.USER_ID_NOT_EXIST, IbsAuthErrConstant.USER_ACCOUNT_NOT_EXIST);
		}
		user.setRealName(SmsDesensitizedUtil.name(user.getRealName()));
		user.setPhone(SmsDesensitizedUtil.phone(user.getPhone()));
		IbsUserinfoVo userinfo = new IbsUserinfoVo();
		BeanUtils.copyProperties(user, userinfo);
		LambdaQueryWrapper<IbsAccountEntity> wrapper = Wrappers.lambdaQuery();
		wrapper.eq(IbsAccountEntity::getUserId, userId);
		List<IbsAccountDto> accountList = ibsAccountEntityMapper.selectList(wrapper).stream().map(account -> {
			IbsAccountDto dto = new IbsAccountDto();
			account.setCardNumber(SmsDesensitizedUtil.cardNo(account.getCardNumber()));
			BeanUtils.copyProperties(account, dto);
			return dto;
		}).collect(Collectors.toList());

		userinfo.setAccountList(accountList);
		return IbsResultResp.success(userinfo);
	}

	@Override
	public IbsResultResp<IbsUserinfoVo> selectByUsername(String userName) {

		LambdaQueryWrapper<IbsUserEntity> userQuery = new LambdaQueryWrapper<>();
		userQuery.eq(IbsUserEntity::getUsername, userName);
		IbsUserEntity user = ibsUserEntityMapper.selectOne(userQuery);
		if (user == null) {
			return IbsResultResp.error(IbsErrorCode.USER_ID_NOT_EXIST, IbsAuthErrConstant.USER_ACCOUNT_NOT_EXIST);
		}
		user.setRealName(SmsDesensitizedUtil.name(user.getRealName()));
		user.setPhone(SmsDesensitizedUtil.phone(user.getPhone()));
		IbsUserinfoVo userinfo = new IbsUserinfoVo();
		BeanUtils.copyProperties(user, userinfo);
		LambdaQueryWrapper<IbsAccountEntity> wrapper = Wrappers.lambdaQuery();
		wrapper.eq(IbsAccountEntity::getUserId, user.getUserId());
		List<IbsAccountDto> accountList = ibsAccountEntityMapper.selectList(wrapper).stream().map(account -> {
			IbsAccountDto dto = new IbsAccountDto();
			account.setCardNumber(SmsDesensitizedUtil.cardNo(account.getCardNumber()));
			BeanUtils.copyProperties(account, dto);
			return dto;
		}).collect(Collectors.toList());

		userinfo.setAccountList(accountList);
		return IbsResultResp.success(userinfo);
	}

	@Override
	public IbsResultResp<Page<IbsUserinfoVo>> queryPage(IbsUserinfoReq query) {

		Long adminId = UserContext.getCurrentAdminId();
		String adminUsername = UserContext.getCurrentAdminUsername();
		if (adminId == null || adminUsername == null) {
			log.warn("非管理员尝试查询用户列表，无权限");
			return IbsResultResp.error(IbsErrorCode.NOT_LOGIN_WITH_ADMIN, IbsAuthErrConstant.NOT_LOGIN_WITH_ADMIN);
		}

		if (query == null) {
			query = new IbsUserinfoReq();
		}

		Page<IbsUserEntity> page = new Page<>(query.getPageNum(), query.getPageSize());
		log.info("分页查询用户信息，pageNum: {}, pageSize: {}", query.getPageNum(), query.getPageSize());

		LambdaQueryWrapper<IbsUserEntity> queryWrapper = new LambdaQueryWrapper<>();
		if (query.getUserId() != null) {
			queryWrapper.eq(IbsUserEntity::getUserId, query.getUserId());
		}
		if (StringUtils.isNotBlank(query.getUsername())) {
			queryWrapper.eq(IbsUserEntity::getUsername, query.getUsername());
		}
		if (StringUtils.isNotBlank(query.getPhone())) {
			queryWrapper.eq(IbsUserEntity::getPhone, query.getPhone());
		}
		if (StringUtils.isNotBlank(query.getIdCard())) {
			queryWrapper.eq(IbsUserEntity::getIdCard, query.getIdCard());
		}
		if ((query.getStatus()) != null) {
			queryWrapper.eq(IbsUserEntity::getStatus, query.getStatus());
		}
		if (StringUtils.isNotBlank(query.getRealName())) {
			queryWrapper.like(IbsUserEntity::getRealName, query.getRealName());
		}
		queryWrapper.orderByDesc(IbsUserEntity::getUserId);
		Page<IbsUserEntity> recordPage = ibsUserEntityMapper.selectPage(page, queryWrapper);

		// 转换范围给前端用于展示的VO
		var voList = recordPage.getRecords().stream().map(record -> {
			record.setRealName(SmsDesensitizedUtil.name(record.getRealName()));
			record.setPhone(SmsDesensitizedUtil.phone(record.getPhone()));
			IbsUserinfoVo vo = new IbsUserinfoVo();
			BeanUtils.copyProperties(record, vo);
			return vo;
		}).collect(Collectors.toList());
		Page<IbsUserinfoVo> dtoPage = new Page<>(recordPage.getCurrent(), recordPage.getSize(), recordPage.getTotal());
		dtoPage.setRecords(voList);
		return IbsResultResp.success(dtoPage);
	}

}
