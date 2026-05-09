package com.pib.ibs.user.service;

import java.util.Map;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pib.ibs.common.resp.IbsResultResp;
import com.pib.ibs.user.entity.IbsTransferLimitConfigEntity;
import com.pib.ibs.user.model.dto.IbsTransferLimitConfigDto;
import com.pib.ibs.user.model.req.IbsTransferLimitChangeReq;
import com.pib.ibs.user.model.req.IbsTransferLimitQueryReq;

public interface IIbsTransferLimitConfigService {

    /** 修改限额 */
	IbsResultResp<IbsTransferLimitConfigEntity> limitConfigUpdate(IbsTransferLimitChangeReq req);

    /** 分页查询限额设置 */
	IbsResultResp<Page<IbsTransferLimitConfigDto>> queryPage(IbsTransferLimitQueryReq query);

    /** 根据ID查询限额设置 */
	IbsResultResp<IbsTransferLimitConfigEntity> selectById(Long configId);

    /** 根据ID删除限额设置 */
	IbsResultResp<Boolean> deleteById(Long configId);

    /** 批量模拟数据 */
	IbsResultResp<Map<String, Object>> batchMock(String count);
}
