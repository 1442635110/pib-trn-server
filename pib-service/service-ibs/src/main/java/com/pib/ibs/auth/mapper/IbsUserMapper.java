package com.pib.ibs.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pib.ibs.auth.entity.IbsConfigLogEntity;
import com.pib.ibs.auth.entity.IbsUserEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IbsUserMapper extends BaseMapper<IbsUserEntity> {

}
