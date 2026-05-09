package com.pib.ibs.user.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pib.ibs.common.constant.IbsAuthErrConstant;
import com.pib.ibs.common.constant.IbsConstant;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.resp.IbsResultResp;
import com.pib.ibs.user.entity.IbsTransferLimitConfigEntity;
import com.pib.ibs.user.model.dto.IbsTransferLimitConfigDto;
import com.pib.ibs.user.model.req.IbsTransferLimitChangeReq;
import com.pib.ibs.user.model.req.IbsTransferLimitQueryReq;
import com.pib.ibs.user.service.IIbsTransferLimitConfigService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/limit")
@Tag(name = "额度管理", description = "用户限额查询，用户限额修改，用户限额删除")
public class IbsTransferLimitController {

	@Autowired
	private IIbsTransferLimitConfigService transferLimitService;


	 /**
     * 分页查询限额设定列表
     */
    @PostMapping("/list")
    public IbsResultResp<Page<IbsTransferLimitConfigDto>> queryPage(@RequestBody IbsTransferLimitQueryReq query) {
        // 分页参数校验和默认值设置
        int pageNum = query.getPageNum() == null || query.getPageNum() <= 0 ? 1 : query.getPageNum();
        int pageSize = query.getPageSize() == null || query.getPageSize() <= 0 ? IbsConstant.PAGE_SIZE_DEFAULT : query.getPageSize();
        if (pageSize > IbsConstant.PAGE_SIZE_MAX) {
            pageSize = IbsConstant.PAGE_SIZE_MAX;
        }
        query.setPageNum(pageNum);
        query.setPageSize(pageSize);
        return transferLimitService.queryPage(query);
    }

    /**
     * 查询指定账户的限额设定详情
     */
    @GetMapping("/info/{configId}")
    public IbsResultResp<IbsTransferLimitConfigEntity> getConfigById(@PathVariable("configId") String configId) {
		if (StringUtils.isBlank(configId)) {
			return IbsResultResp.error(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.INVALID_PARAMS);
		}
		if (!StringUtils.isNumeric(configId)) {
			return IbsResultResp.error(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.INVALID_PARAMS);
		}
    	return transferLimitService.selectById(Long.parseLong(configId));
    }

    /**
     * 更新或保存指定账户限额设定（管理员操作，无需密码）
     */
    @PutMapping("/update")
    public IbsResultResp<IbsTransferLimitConfigEntity> updateLimit(@Valid @RequestBody IbsTransferLimitChangeReq req) {
        return transferLimitService.limitConfigUpdate(req);
    }

    /**
     * 根据主键ID删除限额设置
     */
    @DeleteMapping("/delete")
    public IbsResultResp<Boolean> delete(@RequestParam("configId") String configId) {
	    if (StringUtils.isBlank(configId)) {
	        return IbsResultResp.error(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.INVALID_PARAMS);
	    }
	    if (!StringUtils.isNumeric(configId)) {
	        return IbsResultResp.error(IbsErrorCode.INPUT_NOT_NUMBER, IbsAuthErrConstant.INPUT_NOT_NUMBER);
	    }
        return transferLimitService.deleteById(Long.parseLong(configId));
    }

    /**
     * 批量生成模拟数据（仅测试环境）
     */
    @GetMapping("/batch/mock")
    public IbsResultResp<Map<String, Object>> batchMock(@RequestParam("count") String count) {
        return transferLimitService.batchMock(count);
    }

}
