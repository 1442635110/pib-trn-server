package com.pib.ibs.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pib.ibs.auth.constant.IbsAuthErrConstant;
import com.pib.ibs.auth.constant.IbsConstant;
import com.pib.ibs.auth.entity.*;
import com.pib.ibs.auth.mapper.*;
import com.pib.ibs.auth.model.dto.IbsTransferLimitConfigDto;
import com.pib.ibs.auth.model.req.IbsTransferLimitChangeReq;
import com.pib.ibs.auth.model.req.IbsTransferLimitQueryReq;
import com.pib.ibs.auth.service.IIbsTransferLimitConfigService;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.resp.IbsResultResp;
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
    private IbsAdminEntityMapper adminEntityMapper;

    @Autowired
    private IbsUserMapper userMapper;


    /**
     * 限额设定（新增 or 更新）
     *
     * @param req 限额设定请求实体
     * @return 设定结果
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public IbsResultResp<Object> limitConfigUpdate(IbsTransferLimitChangeReq req) {
        try {
            if (req == null || req.getUsername() == null) {
                return IbsResultResp.error(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.INVALID_PARAMS);
            }
            //TODO: 从登陆信息中校验是否管理员登陆,因目前未记录登陆信息，此处模拟传入userId用于校验
            LambdaQueryWrapper<IbsAdminEntity> userQueryWrapper = new LambdaQueryWrapper<>();
            userQueryWrapper.eq(IbsAdminEntity::getUsername, req.getUsername());
            IbsAdminEntity adminEntity = adminEntityMapper.selectOne(userQueryWrapper);
            if (adminEntity == null) {
                return IbsResultResp.error(IbsErrorCode.NOT_LOGIN_WITH_ADMIN, IbsAuthErrConstant.NOT_LOGIN_WITH_ADMIN);
            }

            // 查询当前账户信息
            LambdaQueryWrapper<IbsAccountEntity> accountQueryWrapper = new LambdaQueryWrapper<>();
            accountQueryWrapper.eq(IbsAccountEntity::getCardNumber, req.getCardNumber());
            IbsAccountEntity account = accountMapper.selectOne(accountQueryWrapper);
            if (account == null) {
                // 银行账号无效
                return IbsResultResp.error(IbsErrorCode.INVALID_CARD_NUMBER, IbsAuthErrConstant.INVALID_CARD_NUMBER);
            }

            // 查询当前账户生效的转账限额配置
            LambdaQueryWrapper<IbsTransferLimitConfigEntity> limitQueryWrapper = new LambdaQueryWrapper<>();
            limitQueryWrapper.eq(IbsTransferLimitConfigEntity::getAccountId, account.getAccountId());
            limitQueryWrapper.eq(IbsTransferLimitConfigEntity::getCardNumber, req.getCardNumber());

            IbsConfigLogEntity configLog = new IbsConfigLogEntity();
            configLog.setAccountId(account.getAccountId());
            configLog.setUserId(account.getUserId());
            configLog.setOperator(adminEntity.getAdminId().toString());
            configLog.setCardNumber(account.getCardNumber());

            IbsTransferLimitConfigEntity currentConfig = transferLimitConfigMapper.selectOne(limitQueryWrapper);
            if (currentConfig == null) {
                // 当前账户限额不存在，则使用默认账户限额做更新设置
                currentConfig = new IbsTransferLimitConfigEntity();
                currentConfig.setAccountId(account.getAccountId());
                currentConfig.setCardNumber(req.getCardNumber());
                currentConfig.setUserId(account.getUserId());
                currentConfig.setDailyLimit(new BigDecimal(IbsConstant.DAILY_TXN_LIMIT_DEF.toString()));
                currentConfig.setSingleLimit(new BigDecimal(IbsConstant.SINGLE_TXN_LIMIT_DEF.toString()));
            }
            configLog.setOldDailyLimit(new BigDecimal(currentConfig.getDailyLimit().toString()));
            configLog.setOldSingleLimit(new BigDecimal(currentConfig.getSingleLimit().toString()));

            if (req.getSingleLimit() == null && req.getDailyLimit() == null) {
                // 判断输入限额是否非数字
                return IbsResultResp.error(IbsErrorCode.INPUT_NOT_NUMBER, IbsAuthErrConstant.INPUT_NOT_NUMBER);
            }

            if (req.getSingleLimit() != null && (req.getSingleLimit().compareTo(IbsConstant.SINGLE_TXN_LIMIT_MAX) > 0
                    || req.getSingleLimit().compareTo(IbsConstant.SINGLE_TXN_LIMIT_MIN) < 0)) {
                // 判断单笔限额设定是否超出范围
                return IbsResultResp.error(IbsErrorCode.SINGLE_TXN_LIMIT_EXCEED, IbsAuthErrConstant.SINGLE_TXN_LIMIT_EXCEED);
            } else {
                currentConfig.setSingleLimit(new BigDecimal(req.getSingleLimit().toString()));
                configLog.setNewSingleLimit(new BigDecimal(currentConfig.getSingleLimit().toString()));
            }

            if (req.getDailyLimit() != null && (req.getDailyLimit().compareTo(IbsConstant.DAILY_TXN_LIMIT_MAX) > 0
                    || req.getDailyLimit().compareTo(IbsConstant.DAILY_TXN_LIMIT_MIN) < 0)) {
                // 判断单日限额设定是否超出范围
                return IbsResultResp.error(IbsErrorCode.DAILY_TXN_LIMIT_EXCEED, IbsAuthErrConstant.DAILY_TXN_LIMIT_EXCEED);
            } else {
                currentConfig.setDailyLimit(req.getDailyLimit());
                configLog.setNewDailyLimit(new BigDecimal(currentConfig.getDailyLimit().toString()));
            }
            currentConfig.setUpdatedBy(req.getUsername());
            currentConfig.setUpdatedTime(new Date());
            configLog.setOperationTime(currentConfig.getUpdatedTime());
            // 执行数据库事务更新数据
            updateLimitAndLogAudit(currentConfig, configLog);
            return IbsResultResp.success(currentConfig);
        } catch (Exception exception) {
            log.warn("修改用户转账限额异常", exception);
            return IbsResultResp.error(IbsErrorCode.SAVE_FAILED, IbsAuthErrConstant.SAVE_FAILED);
        }

    }

    @Transactional(rollbackFor = Exception.class)
    public void updateLimitAndLogAudit(IbsTransferLimitConfigEntity limitConfig, IbsConfigLogEntity configLog) {
        if (limitConfig.getConfigId() == null) {
            // 新增限额
            transferLimitConfigMapper.insert(limitConfig);
        } else {
            // 更新限额
            LambdaUpdateWrapper<IbsTransferLimitConfigEntity> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(IbsTransferLimitConfigEntity::getConfigId, limitConfig.getConfigId());
            transferLimitConfigMapper.update(limitConfig, updateWrapper);
        }
        // 插入审计日志
        configLogMapper.insert(configLog);
    }

    public IbsResultResp<Object> queryPage(Page page, IbsTransferLimitQueryReq query) {
        if (query == null) {
            query = new IbsTransferLimitQueryReq();
        }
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
        if (query.getMaxSingleLimit() != null && query.getMaxSingleLimit().compareTo(BigDecimal.ZERO)>0 ) {
            queryWrapper.le(IbsTransferLimitConfigEntity::getSingleLimit, query.getMaxSingleLimit());
        }
        if (query.getMinSingleLimit() != null && query.getMinSingleLimit().compareTo(BigDecimal.ZERO)>0 ) {
            queryWrapper.ge(IbsTransferLimitConfigEntity::getSingleLimit, query.getMinSingleLimit());
        }
        if (query.getCardNumber() != null && query.getCardNumber().length() > 0 && StringUtils.isNumeric(query.getCardNumber())) {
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
        Page<IbsTransferLimitConfigDto> dtoPage = new Page<>(recordPage.getCurrent(), recordPage.getSize(), recordPage.getTotal());
        dtoPage.setRecords(dtoList);
        return IbsResultResp.success(dtoPage);
    }

    @Override
    public IbsResultResp<Object> selectById(Long configId) {
        return IbsResultResp.success(transferLimitConfigMapper.selectById(configId));
    }

    @Override
    public IbsResultResp<Object> deleteById(Long configId) {
        return IbsResultResp.success(transferLimitConfigMapper.deleteById(configId));
    }

    @Override
    public IbsResultResp<Object> batchMock(Long count) {
        try {
            if (count == null || count <= 0) {
                return IbsResultResp.error(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.INVALID_PARAMS);
            }

            // mock user
            IbsUserEntity testUser = new IbsUserEntity();
            testUser.setUsername("zhangsan");
            testUser.setPassword("password");
            testUser.setIdCard("110101199001010000");
            testUser.setRealName("张三");
            testUser.setPhone("13800000001");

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
            for (int i = 0; i < count; i++) {
                entity = new IbsAccountEntity();
                entity.setUserId(queryUser.getUserId());
                entity.setAccountType(IbsConstant.CARD_TYPE_1);
                entity.setCardNumber(String.format("62%s%09d", cardNumberPrefixRandom, i + 1));
                entity.setBalance(BigDecimal.valueOf(ThreadLocalRandom.current().nextFloat(100000, 10000000)));
                accountList.add(entity);
                if (i != 0 && i % 100 == 0) {
                    saveAccountNum += insertAccountBatch(accountList);
                    accountList = new ArrayList<>();
                }
            }
            if(accountList.size() > 0) {
                saveAccountNum += insertAccountBatch(accountList);
            }
            log.info("Insert Test Account: {}", saveAccountNum);
            Map<String, Object> result = new HashMap<>();
            result.put("user", testUser);
            result.put("accountFirst", accountList.get(0));
            result.put("accountLast", accountList.get(accountList.size()-1));
            return IbsResultResp.success(result);
        } catch (Throwable e) {
            log.warn("批量mock插入失败", e);
            return IbsResultResp.error(IbsErrorCode.SERVER_ERROR, IbsAuthErrConstant.SYS_ERROR);
        }

    }

    @Transactional(rollbackFor = Exception.class)
    public int insertAccountBatch(List<IbsAccountEntity> accountList) {
        return accountMapper.insertBatchSomeColumn(accountList);
    }




}
