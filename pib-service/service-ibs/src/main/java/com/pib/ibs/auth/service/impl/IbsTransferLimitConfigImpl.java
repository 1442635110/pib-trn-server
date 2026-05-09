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
import com.pib.ibs.common.exception.IbsBusinessException;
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
     * 限额初始化（新增）
     *
     * @param req 限额设定请求实体
     * @return 设定结果
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public IbsResultResp<Object> limitConfigInit(IbsTransferLimitChangeReq req) {
        try {
            if (req.getSingleLimit() == null || req.getDailyLimit() == null) {
                // 判断输入限额是否非数字
                throw new IbsBusinessException(IbsErrorCode.INPUT_NOT_NUMBER, IbsAuthErrConstant.INPUT_NOT_NUMBER);
            }

            //TODO: 从登陆信息中校验是否管理员登陆,因目前未记录登陆信息，此处模拟传入userId用于校验
            LambdaQueryWrapper<IbsAdminEntity> userQueryWrapper = new LambdaQueryWrapper<>();
            userQueryWrapper.eq(IbsAdminEntity::getUsername, req.getUsername());
            IbsAdminEntity adminEntity = adminEntityMapper.selectOne(userQueryWrapper);
            if (adminEntity == null) {
                throw new IbsBusinessException(IbsErrorCode.NOT_LOGIN_WITH_ADMIN, IbsAuthErrConstant.NOT_LOGIN_WITH_ADMIN);
            }

            // 查询当前账户信息
            LambdaQueryWrapper<IbsAccountEntity> accountQueryWrapper = new LambdaQueryWrapper<>();
            accountQueryWrapper.eq(IbsAccountEntity::getCardNumber, req.getCardNumber());
            IbsAccountEntity account = accountMapper.selectOne(accountQueryWrapper);
            if (account == null) {// 银行账号无效
                throw new IbsBusinessException(IbsErrorCode.INVALID_CARD_NUMBER, IbsAuthErrConstant.INVALID_CARD_NUMBER);
            }

            // 查询当前账户生效的转账限额配置
            LambdaQueryWrapper<IbsTransferLimitConfigEntity> limitQueryWrapper = new LambdaQueryWrapper<>();
            limitQueryWrapper.eq(IbsTransferLimitConfigEntity::getAccountId, account.getAccountId());
            limitQueryWrapper.eq(IbsTransferLimitConfigEntity::getCardNumber, req.getCardNumber());
            IbsTransferLimitConfigEntity limitConfig = transferLimitConfigMapper.selectOne(limitQueryWrapper);
            if (limitConfig != null) {
                // 限额配置已存在，不需要初始化
                throw new IbsBusinessException(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.SYS_ERROR);
            }
            limitConfig = getLimitConfig(req, account);
            // 准备审计日志信息
            IbsConfigLogEntity configLog = getIbsConfigLog(account, adminEntity, limitConfig);

            // 新增限额
            transferLimitConfigMapper.insert(limitConfig);
            // 插入审计日志
            configLogMapper.insert(configLog);
            return IbsResultResp.success(limitConfig);
        } catch (Exception exception) {
            if (exception instanceof  IbsBusinessException) {
                log.error("配置转账限额异常，username: {}", req.getUsername(), exception);
                throw (IbsBusinessException) exception;
            } else {
                log.warn("配置转账限额异常，username: {}", req.getUsername(),exception);
                throw new IbsBusinessException(IbsErrorCode.SAVE_FAILED, IbsAuthErrConstant.SAVE_FAILED);
            }
        }
    }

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
            if (req.getSingleLimit() == null || req.getDailyLimit() == null) {
                // 判断输入限额是否非数字
                throw new IbsBusinessException(IbsErrorCode.INPUT_NOT_NUMBER, IbsAuthErrConstant.INPUT_NOT_NUMBER);
            }

            //TODO: 从登陆信息中校验是否管理员登陆,因目前未记录登陆信息，此处模拟传入userId用于校验
            LambdaQueryWrapper<IbsAdminEntity> userQueryWrapper = new LambdaQueryWrapper<>();
            userQueryWrapper.eq(IbsAdminEntity::getUsername, req.getUsername());
            IbsAdminEntity adminEntity = adminEntityMapper.selectOne(userQueryWrapper);
            if (adminEntity == null) {
                throw new IbsBusinessException(IbsErrorCode.NOT_LOGIN_WITH_ADMIN, IbsAuthErrConstant.NOT_LOGIN_WITH_ADMIN);
            }

            // 查询当前账户信息
            LambdaQueryWrapper<IbsAccountEntity> accountQueryWrapper = new LambdaQueryWrapper<>();
            accountQueryWrapper.eq(IbsAccountEntity::getCardNumber, req.getCardNumber());
            IbsAccountEntity account = accountMapper.selectOne(accountQueryWrapper);
            if (account == null) {// 银行账号无效
                throw new IbsBusinessException(IbsErrorCode.INVALID_CARD_NUMBER, IbsAuthErrConstant.INVALID_CARD_NUMBER);
            }

            // 查询当前账户生效的转账限额配置
            LambdaQueryWrapper<IbsTransferLimitConfigEntity> limitQueryWrapper = new LambdaQueryWrapper<>();
            limitQueryWrapper.eq(IbsTransferLimitConfigEntity::getAccountId, account.getAccountId());
            limitQueryWrapper.eq(IbsTransferLimitConfigEntity::getCardNumber, req.getCardNumber());
            IbsTransferLimitConfigEntity limitConfig = transferLimitConfigMapper.selectOne(limitQueryWrapper);
            if (limitConfig == null) {
                // 当前账户限额不存在，则使用默认账户限额做更新设置
                limitConfig = getLimitConfig(req, account);
            } else {
                limitConfig.setSingleLimit(new BigDecimal(req.getSingleLimit().toString()));
                limitConfig.setDailyLimit(req.getDailyLimit());
                limitConfig.setUpdatedBy(req.getUsername());
                limitConfig.setUpdatedTime(new Date());
            }

            // 准备审计日志信息
            IbsConfigLogEntity configLog = getIbsConfigLog(account, adminEntity, limitConfig);

            // 执行数据库事务更新数据
            updateLimitAndLogAudit(limitConfig, configLog);
            return IbsResultResp.success(limitConfig);
        } catch (Exception exception) {
            if (exception instanceof  IbsBusinessException) {
                log.error("配置转账限额异常，username: {}", req.getUsername(), exception);
                throw (IbsBusinessException) exception;
            } else {
                log.warn("配置转账限额异常，username: {}", req.getUsername(),exception);
                throw new IbsBusinessException(IbsErrorCode.SAVE_FAILED, IbsAuthErrConstant.SAVE_FAILED);
            }
        }

    }

    private static IbsTransferLimitConfigEntity getLimitConfig(IbsTransferLimitChangeReq req, IbsAccountEntity account) {
        IbsTransferLimitConfigEntity limitConfig= new IbsTransferLimitConfigEntity();
        limitConfig.setAccountId(account.getAccountId());
        limitConfig.setCardNumber(req.getCardNumber());
        limitConfig.setUserId(account.getUserId());
        limitConfig.setDailyLimit(new BigDecimal(IbsConstant.DAILY_TXN_LIMIT_DEF.toString()));
        limitConfig.setSingleLimit(new BigDecimal(IbsConstant.SINGLE_TXN_LIMIT_DEF.toString()));
        limitConfig.setUpdatedBy(req.getUsername());
        limitConfig.setUpdatedTime(new Date());
        return limitConfig;
    }

    private static IbsConfigLogEntity getIbsConfigLog(IbsAccountEntity account, IbsAdminEntity adminEntity, IbsTransferLimitConfigEntity limitConfig) {
        IbsConfigLogEntity configLog = new IbsConfigLogEntity();
        configLog.setAccountId(account.getAccountId());
        configLog.setUserId(account.getUserId());
        configLog.setOperator(adminEntity.getAdminId().toString());
        configLog.setCardNumber(account.getCardNumber());
        configLog.setOldDailyLimit(new BigDecimal(limitConfig.getDailyLimit().toString()));
        configLog.setOldSingleLimit(new BigDecimal(limitConfig.getSingleLimit().toString()));
        configLog.setNewSingleLimit(new BigDecimal(limitConfig.getSingleLimit().toString()));
        configLog.setNewDailyLimit(new BigDecimal(limitConfig.getDailyLimit().toString()));
        configLog.setOperationTime(limitConfig.getUpdatedTime());
        return configLog;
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


   public IbsResultResp<Object> queryByPage(Page page) {
        LambdaQueryWrapper<IbsTransferLimitConfigEntity> queryWrapper = new LambdaQueryWrapper<>();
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
