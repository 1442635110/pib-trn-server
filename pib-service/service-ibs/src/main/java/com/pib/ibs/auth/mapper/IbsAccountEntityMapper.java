package com.pib.ibs.auth.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pib.ibs.auth.entity.IbsAccountEntity;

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
