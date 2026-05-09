package com.pib.ibs.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pib.ibs.user.entity.IbsAccountEntity;

import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 银行账户信息表 Mapper 接口
 * </p>
 *
 * @author user
 * @since 2026-04-23
 */

import java.util.List;

@Mapper
public interface IbsAccountEntityMapper extends BaseMapper<IbsAccountEntity> {
    /**
     * 批量插入部分字段
     * @param entityList 实体列表
     * @return 插入成功的数量
     */
    int insertBatchSomeColumn(List<IbsAccountEntity> entityList);
}
