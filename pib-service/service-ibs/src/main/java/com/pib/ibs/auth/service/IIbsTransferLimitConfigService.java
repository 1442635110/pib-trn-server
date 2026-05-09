package com.pib.ibs.auth.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pib.ibs.auth.model.req.IbsTransferLimitChangeReq;
import com.pib.ibs.auth.model.req.IbsTransferLimitQueryReq;
import com.pib.ibs.common.resp.IbsResultResp;

public interface IIbsTransferLimitConfigService {

    /** 初始化限额 */
    IbsResultResp limitConfigInit(IbsTransferLimitChangeReq req);

    /** 修改限额 */
    IbsResultResp limitConfigUpdate(IbsTransferLimitChangeReq req);

    /** 分页查询限额设置 */
    IbsResultResp queryByPage(Page page);

    /** 分页查询限额设置 */
    IbsResultResp queryPage(Page page, IbsTransferLimitQueryReq query);

    /** 根据ID查询限额设置 */
    IbsResultResp selectById(Long configId);

    /** 根据ID删除限额设置 */
    IbsResultResp deleteById(Long configId);

    /** 批量模拟数据 */
    IbsResultResp batchMock(Long count);
}
