package com.pib.ibs.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pib.ibs.common.constant.IbsAuthErrConstant;
import com.pib.ibs.common.constant.IbsConstant;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.resp.IbsResultResp;
import com.pib.ibs.common.util.UserContext;
import com.pib.ibs.user.entity.IbsAccountEntity;
import com.pib.ibs.user.entity.IbsConfigLogEntity;
import com.pib.ibs.user.entity.IbsTransferLimitConfigEntity;
import com.pib.ibs.user.entity.IbsUserEntity;
import com.pib.ibs.user.mapper.IbsAccountEntityMapper;
import com.pib.ibs.user.mapper.IbsConfigLogMapper;
import com.pib.ibs.user.mapper.IbsTransferLimitConfigMapper;
import com.pib.ibs.user.mapper.IbsUserEntityMapper;
import com.pib.ibs.user.model.dto.IbsTransferLimitConfigDto;
import com.pib.ibs.user.model.req.IbsTransferLimitChangeReq;
import com.pib.ibs.user.model.req.IbsTransferLimitQueryReq;
import com.pib.ibs.user.service.IIbsTransferLimitConfigService;

import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class IbsTransferLimitConfigImpl implements IIbsTransferLimitConfigService {
	private static final Logger log = LoggerFactory.getLogger(IbsTransferLimitConfigImpl.class);

	@Autowired
	private IbsTransferLimitConfigMapper transferLimitConfigMapper;

	@Autowired
	private IbsConfigLogMapper configLogMapper;

	@Autowired
	private IbsAccountEntityMapper accountMapper;

	@Autowired
	private IbsUserEntityMapper userMapper;
	
	private static final int MAX_BATCH_MOCK_COUNT = 1000;
	private static final int BATCH_INSERT_SIZE = 100;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public IbsResultResp<IbsTransferLimitConfigEntity> limitConfigUpdate(IbsTransferLimitChangeReq req) {

	    // 1. 从安全上下文获取管理员信息
	    Long adminId = UserContext.getCurrentAdminId();
	    String adminUsername = UserContext.getCurrentAdminUsername();
	    if (adminId == null || adminUsername == null) {
	        log.warn("非管理员尝试修改限额配置，无权限");
	        return IbsResultResp.error(IbsErrorCode.NOT_LOGIN_WITH_ADMIN, IbsAuthErrConstant.NOT_LOGIN_WITH_ADMIN);
	    }

	    // 2. 参数基础校验
	    if (req == null) {
	        return IbsResultResp.error(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.INVALID_PARAMS);
	    }
	    if (req.getSingleLimit() == null && req.getDailyLimit() == null) {
	        return IbsResultResp.error(IbsErrorCode.INPUT_NOT_NUMBER, IbsAuthErrConstant.INPUT_NOT_NUMBER);
	    }
	    if (req.getSingleLimit() != null) {
	        if (req.getSingleLimit().compareTo(IbsConstant.SINGLE_TXN_LIMIT_MAX) > 0 ||
	            req.getSingleLimit().compareTo(IbsConstant.SINGLE_TXN_LIMIT_MIN) < 0) {
	            return IbsResultResp.error(IbsErrorCode.SINGLE_TXN_LIMIT_EXCEED, IbsAuthErrConstant.SINGLE_TXN_LIMIT_EXCEED);
	        }
	    }
	    if (req.getDailyLimit() != null) {
	        if (req.getDailyLimit().compareTo(IbsConstant.DAILY_TXN_LIMIT_MAX) > 0 ||
	            req.getDailyLimit().compareTo(IbsConstant.DAILY_TXN_LIMIT_MIN) < 0) {
	            return IbsResultResp.error(IbsErrorCode.DAILY_TXN_LIMIT_EXCEED, IbsAuthErrConstant.DAILY_TXN_LIMIT_EXCEED);
	        }
	    }

	    // 3. 查询账户信息
	    LambdaQueryWrapper<IbsAccountEntity> accountQuery = new LambdaQueryWrapper<>();
	    accountQuery.eq(IbsAccountEntity::getCardNumber, req.getCardNumber());
	    IbsAccountEntity account = accountMapper.selectOne(accountQuery);
	    if (account == null) {
	        return IbsResultResp.error(IbsErrorCode.INVALID_CARD_NUMBER, IbsAuthErrConstant.INVALID_CARD_NUMBER);
	    }

	    // 4. 查询当前生效的转账限额配置
	    LambdaQueryWrapper<IbsTransferLimitConfigEntity> limitQuery = new LambdaQueryWrapper<>();
	    limitQuery.eq(IbsTransferLimitConfigEntity::getAccountId, account.getAccountId())
	              .eq(IbsTransferLimitConfigEntity::getCardNumber, req.getCardNumber());
	    IbsTransferLimitConfigEntity currentConfig = transferLimitConfigMapper.selectOne(limitQuery);
	    boolean isNew = (currentConfig == null);
	    if (isNew) {
	        currentConfig = new IbsTransferLimitConfigEntity();
	        currentConfig.setAccountId(account.getAccountId());
	        currentConfig.setCardNumber(req.getCardNumber());
	        currentConfig.setUserId(account.getUserId());
	        currentConfig.setDailyLimit(new BigDecimal(IbsConstant.DAILY_TXN_LIMIT_DEF.toString()));
	        currentConfig.setSingleLimit(new BigDecimal(IbsConstant.SINGLE_TXN_LIMIT_DEF.toString()));
	    }

	    // 5. 构建审计日志（旧值完整记录，新值先默认为旧值，避免日志缺失）
	    IbsConfigLogEntity configLog = new IbsConfigLogEntity();
	    configLog.setAccountId(account.getAccountId());
	    configLog.setUserId(account.getUserId());
	    configLog.setOperator(adminId.toString());          // 操作人ID
	    configLog.setCardNumber(account.getCardNumber());
	    configLog.setOldDailyLimit(currentConfig.getDailyLimit());
	    configLog.setOldSingleLimit(currentConfig.getSingleLimit());
	    configLog.setNewDailyLimit(currentConfig.getDailyLimit());   // 先复制旧值
	    configLog.setNewSingleLimit(currentConfig.getSingleLimit()); // 先复制旧值

	    // 6. 应用变更（只修改非空字段）
	    if (req.getSingleLimit() != null) {
	        currentConfig.setSingleLimit(req.getSingleLimit());
	        configLog.setNewSingleLimit(req.getSingleLimit());
	    }
	    if (req.getDailyLimit() != null) {
	        currentConfig.setDailyLimit(req.getDailyLimit());
	        configLog.setNewDailyLimit(req.getDailyLimit());
	    }
	    currentConfig.setUpdatedBy(adminUsername);
	    currentConfig.setUpdatedTime(new Date());
	    configLog.setOperationTime(currentConfig.getUpdatedTime());

	    // 7. 执行数据库操作（insert/update + 日志）
	    if (isNew) {
	        transferLimitConfigMapper.insert(currentConfig);
	    } else {
	        LambdaUpdateWrapper<IbsTransferLimitConfigEntity> updateWrapper = new LambdaUpdateWrapper<>();
	        updateWrapper.eq(IbsTransferLimitConfigEntity::getConfigId, currentConfig.getConfigId());
	        transferLimitConfigMapper.update(currentConfig, updateWrapper);
	    }
	    configLogMapper.insert(configLog);

	    log.info("限额更新成功，configId: {}, cardNumber: {}, operator: {}", 
	             currentConfig.getConfigId(), req.getCardNumber(), adminUsername);
	    return IbsResultResp.success(currentConfig);
	}

	public IbsResultResp<Page<IbsTransferLimitConfigDto>> queryPage(IbsTransferLimitQueryReq query)  {

		if (query == null) {
			query = new IbsTransferLimitQueryReq();
		}

//		int pageNum = query.getPageNum() != null ? query.getPageNum() : 1;
//		int pageSize = query.getPageSize() != null ? query.getPageSize() : IbsConstant.PAGE_SIZE_DEFAULT;
//
//		if (pageNum <= 0) {
//			log.warn("分页参数 pageNum 非法: {}，已修正为 1", query.getPageNum());
//			pageNum = 1;
//		}
//		if (pageSize <= 0) {
//			log.warn("分页参数 pageSize 非法: {}，已修正为默认值 {}", query.getPageSize(), IbsConstant.PAGE_SIZE_DEFAULT);
//			pageSize = IbsConstant.PAGE_SIZE_DEFAULT;
//		}
//		if (pageSize > IbsConstant.PAGE_SIZE_MAX) {
//			log.warn("分页参数 pageSize 超过最大值: {}，已限制为 {}", query.getPageSize(), IbsConstant.PAGE_SIZE_MAX);
//			pageSize = IbsConstant.PAGE_SIZE_MAX;
//		}
//
		Page<IbsTransferLimitConfigEntity> page = new Page<>(query.getPageNum(), query.getPageSize());
//		log.info("分页查询限额配置，pageNum: {}, pageSize: {}", pageNum, pageSize);

		LambdaQueryWrapper<IbsTransferLimitConfigEntity> queryWrapper = new LambdaQueryWrapper<>();
		if (query.getUserId() != null) {
			queryWrapper.eq(IbsTransferLimitConfigEntity::getUserId, query.getUserId());
		}
		if (query.getMaxDailyLimit() != null && query.getMaxDailyLimit().compareTo(BigDecimal.ZERO) > 0) {
			queryWrapper.le(IbsTransferLimitConfigEntity::getDailyLimit, query.getMaxDailyLimit());
		}
		if (query.getMinDailyLimit() != null && query.getMinDailyLimit().compareTo(BigDecimal.ZERO) > 0) {
			queryWrapper.ge(IbsTransferLimitConfigEntity::getDailyLimit, query.getMinDailyLimit());
		}
		if (query.getMaxSingleLimit() != null && query.getMaxSingleLimit().compareTo(BigDecimal.ZERO) > 0) {
			queryWrapper.le(IbsTransferLimitConfigEntity::getSingleLimit, query.getMaxSingleLimit());
		}
		if (query.getMinSingleLimit() != null && query.getMinSingleLimit().compareTo(BigDecimal.ZERO) > 0) {
			queryWrapper.ge(IbsTransferLimitConfigEntity::getSingleLimit, query.getMinSingleLimit());
		}
		if (query.getCardNumber() != null && query.getCardNumber().length() > 0
				&& StringUtils.isNumeric(query.getCardNumber())) {
			queryWrapper.like(IbsTransferLimitConfigEntity::getCardNumber, query.getCardNumber());
		}
		queryWrapper.orderByDesc(IbsTransferLimitConfigEntity::getConfigId);
		Page<IbsTransferLimitConfigEntity> recordPage = transferLimitConfigMapper.selectPage(page, queryWrapper);
		// 转换范围给前端用于展示的dto
		var dtoList = recordPage.getRecords().stream().map(record -> {
			IbsTransferLimitConfigDto dto = new IbsTransferLimitConfigDto();
			BeanUtils.copyProperties(record, dto);
			return dto;
		}).collect(Collectors.toList());
		Page<IbsTransferLimitConfigDto> dtoPage = new Page<>(recordPage.getCurrent(), recordPage.getSize(),
				recordPage.getTotal());
		dtoPage.setRecords(dtoList);
		return IbsResultResp.success(dtoPage);
	}

	@Override
	public IbsResultResp<IbsTransferLimitConfigEntity> selectById(Long configId) {
		return IbsResultResp.success(transferLimitConfigMapper.selectById(configId));
	}

	@Override
	public IbsResultResp<Boolean> deleteById(Long configId) {
	    try {
	        int rows = transferLimitConfigMapper.deleteById(configId);
	        boolean success = rows > 0;
	        log.info("删除限额配置，configId: {}, result: {}", configId, success);
	        return IbsResultResp.success(success);  // ✅ 返回 IbsResultResp<Boolean>
	    } catch (Exception e) {
	        log.error("删除限额配置失败，configId: {}", configId, e);
	        return IbsResultResp.error(IbsErrorCode.SERVER_ERROR, IbsAuthErrConstant.SYS_ERROR);
	    }
	}

	@Override
	@Transactional
	public IbsResultResp<Map<String, Object>> batchMock(String count) {

		if (StringUtils.isBlank(count)) {
			return IbsResultResp.error(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.INVALID_PARAMS);
		}
		if (!StringUtils.isNumeric(count)) {
			return IbsResultResp.error(IbsErrorCode.INPUT_NOT_NUMBER, IbsAuthErrConstant.INPUT_NOT_NUMBER);
		}
		if (Long.parseLong(count) > MAX_BATCH_MOCK_COUNT) {
			return IbsResultResp.error(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.INVALID_PARAMS);
		}

		try {
			if (count == null || Long.parseLong(count) <= 0) {
				return IbsResultResp.error(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.INVALID_PARAMS);
			}

			// mock user
			IbsUserEntity testUser = new IbsUserEntity();
			testUser.setUsername("zhangsan");
			testUser.setPassword("password");
			testUser.setIdCard("110101199001010000");
			testUser.setRealName("张三");
			testUser.setPhone("13800000001");
			testUser.setCreatedTime(new Date());
			testUser.setUpdatedTime(new Date());
			testUser.setStatus(1);

			LambdaQueryWrapper<IbsUserEntity> userQuery = new LambdaQueryWrapper<>();
			userQuery.eq(IbsUserEntity::getUsername, testUser.getUsername());
			IbsUserEntity queryUser = userMapper.selectOne(userQuery);
			if (queryUser == null) {
				userMapper.insert(testUser);
				queryUser = userMapper.selectOne(userQuery);
				log.info("Insert Test User: {}", testUser.getUserId());
			}

			// mock account
			List<IbsAccountEntity> accountList = new ArrayList<>();
			IbsAccountEntity entity;
			int saveAccountNum = 0;
			String cardNumberPrefixRandom = RandomStringUtils.randomNumeric(6);
			for (int i = 0; i < Long.parseLong(count); i++) {
				entity = new IbsAccountEntity();
				entity.setUserId(queryUser.getUserId());
				entity.setAccountType(IbsConstant.DEBIT_CARD);
				entity.setCardNumber(String.format("62%s%09d", cardNumberPrefixRandom, i + 1));
				entity.setBalance(BigDecimal.valueOf(ThreadLocalRandom.current().nextFloat(100000, 10000000)));
				entity.setStatus(1);
				entity.setCreatedTime(new Date());
				accountList.add(entity);
				if (i != 0 && i % BATCH_INSERT_SIZE == 0) {
					saveAccountNum += insertAccountBatch(accountList);
					accountList = new ArrayList<>();
				}
			}
			if (accountList.size() > 0) {
				saveAccountNum += insertAccountBatch(accountList);
			}
			log.info("Insert Test Account: {}", saveAccountNum);
			Map<String, Object> result = new HashMap<>();
			result.put("user", testUser);
			result.put("accountFirst", accountList.get(0));
			result.put("accountLast", accountList.get(accountList.size() - 1));
			return IbsResultResp.success(result);
		} catch (Exception e) {
			log.warn("批量mock插入失败", e);
			return IbsResultResp.error(IbsErrorCode.SERVER_ERROR, IbsAuthErrConstant.SYS_ERROR);
		}

	}

	@Transactional(rollbackFor = Exception.class)
	public int insertAccountBatch(List<IbsAccountEntity> accountList) {
		return accountMapper.insertBatchSomeColumn(accountList);
	}

}