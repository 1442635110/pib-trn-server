package com.pib.ibs.auth.controller;

import com.alibaba.excel.util.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pib.ibs.auth.constant.IbsAuthErrConstant;
import com.pib.ibs.auth.constant.IbsConstant;
import com.pib.ibs.auth.entity.IbsTransferLimitConfigEntity;
import com.pib.ibs.auth.model.dto.IbsTransferLimitConfigDto;
import com.pib.ibs.auth.model.req.IbsLoginReq;
import com.pib.ibs.auth.model.req.IbsTransferLimitChangeReq;
import com.pib.ibs.auth.model.req.IbsTransferLimitQueryReq;
import com.pib.ibs.auth.service.IIbsLoginService;
import com.pib.ibs.auth.service.IIbsTransferLimitConfigService;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.resp.IbsResultResp;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/limit")
public class IbsTransferLimitController {

    private static final Logger log = LoggerFactory.getLogger(IbsTransferLimitController.class);
    @Autowired
    private IIbsTransferLimitConfigService transferLimitService;

    @Autowired
    private IIbsLoginService loginService;

    /**
     * 分也搜索查询限额设定列表
     *
     * @param query 查询条件
     * @return 查询结果
     */
    @PostMapping("/list")
    @ResponseBody
    public IbsResultResp<IbsTransferLimitConfigDto> queryPage(@RequestBody IbsTransferLimitQueryReq query) {
        int pageNum = query.getPageNum() != null ? query.getPageNum() : 1;
        int pageSize = query.getPageSize() != null ? query.getPageSize() : IbsConstant.PAGE_SIZE_DEFAULT;

        if (pageNum <= 0) {
            log.warn("分页参数 pageNum 非法: {}，已修正为 1", query.getPageNum());
            pageNum = 1;
        }
        if (pageSize <= 0) {
            log.warn("分页参数 pageSize 非法: {}，已修正为默认值 {}", query.getPageSize(), IbsConstant.PAGE_SIZE_DEFAULT);
            pageSize = IbsConstant.PAGE_SIZE_DEFAULT;
        }
        if (pageSize > IbsConstant.PAGE_SIZE_MAX) {
            log.warn("分页参数 pageSize 超过最大值: {}，已限制为 {}", query.getPageSize(), IbsConstant.PAGE_SIZE_MAX);
            pageSize = IbsConstant.PAGE_SIZE_MAX;
        }

        Page<IbsTransferLimitConfigDto> page = new Page<>(pageNum, pageSize);
        log.info("分页查询限额配置，pageNum: {}, pageSize: {}", pageNum, pageSize);

        return transferLimitService.queryPage(page, query);
    }

    /**
     * 查询指定账户的限额设定
     *
     * @param configId 限额设定记录ID
     * @return 限额设定详情
     */
    @GetMapping("/info/{configId}")
    @ResponseBody
    public IbsResultResp<IbsTransferLimitConfigEntity> queryPage(@PathVariable("configId") String configId) {
        if (StringUtils.isBlank(configId)) {
            return IbsResultResp.error(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.INVALID_PARAMS);
        }
        if (!StringUtils.isNumeric(configId)) {
            return IbsResultResp.error(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.INVALID_PARAMS);
        }
        return transferLimitService.selectById(Long.parseLong(configId));
    }

    /**
     * 更新或保存指定账户限额设定
     *
     * @param req 更新条件
     * @return 更新结果
     */
    @PutMapping("/update")
    @ResponseBody
    public IbsResultResp<Object> updateLimit(@RequestBody IbsTransferLimitChangeReq req) {
        if (req == null) {
            return IbsResultResp.error(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.INVALID_PARAMS);
        }

        if (StringUtils.isBlank(req.getUsername()) || StringUtils.isBlank(req.getPassword())) {
            return IbsResultResp.error(IbsErrorCode.NOT_LOGIN_WITH_ADMIN, IbsAuthErrConstant.NOT_LOGIN_WITH_ADMIN);
        }

        try {
            IbsLoginReq loginReq = new IbsLoginReq();
            loginReq.setUsername(req.getUsername());
            loginReq.setPassword(req.getPassword());
            loginReq.setSuperAdmin("1");

            IbsResultResp<Object> loginResp = loginService.login(loginReq);
            if (loginResp == null || loginResp.getCode() != IbsErrorCode.SUCCESS.getCode()) {
                log.warn("管理员二次验证失败，username: {}", req.getUsername());
                return IbsResultResp.error(IbsErrorCode.NOT_LOGIN_WITH_ADMIN, IbsAuthErrConstant.NOT_LOGIN_WITH_ADMIN);
            }

            log.info("管理员二次验证成功，username: {}", req.getUsername());
            return transferLimitService.limitConfigUpdate(req);
        } catch (Exception e) {
            log.error("管理员二次验证异常，username: {}", req.getUsername(), e);
            return IbsResultResp.error(IbsErrorCode.SERVER_ERROR, IbsAuthErrConstant.SYS_ERROR);
        }
    }

    /**
     * 根据主键ID删除限额设置
     *
     * @param configId 限额设定记录ID
     * @return 删除结果
     */
    @DeleteMapping("/delete")
    @ResponseBody
    public IbsResultResp<Object> delete(@RequestParam("configId") String configId) {
        if (StringUtils.isBlank(configId)) {
            return IbsResultResp.error(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.INVALID_PARAMS);
        }
        if (!StringUtils.isNumeric(configId)) {
            return IbsResultResp.error(IbsErrorCode.INPUT_NOT_NUMBER, IbsAuthErrConstant.INPUT_NOT_NUMBER);
        }
        try {
            log.info("删除限额配置，configId: {}", configId);
            IbsResultResp<Object> result = transferLimitService.deleteById(Long.parseLong(configId));
            log.info("删除限额配置完成，configId: {}, result: {}", configId, result.getCode());
            return result;
        } catch (Exception e) {
            log.error("删除限额配置失败，configId: {}", configId, e);
            return IbsResultResp.error(IbsErrorCode.SERVER_ERROR, IbsAuthErrConstant.SYS_ERROR);
        }
    }

    @GetMapping("/batch/mock")
    @ResponseBody
    public IbsResultResp<Object> batchMock(@RequestParam("count") String count) {
        if (StringUtils.isBlank(count)) {
            return IbsResultResp.error(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.INVALID_PARAMS);
        }
        if (!StringUtils.isNumeric(count)) {
            return IbsResultResp.error(IbsErrorCode.INPUT_NOT_NUMBER, IbsAuthErrConstant.INPUT_NOT_NUMBER);
        }
        if (Long.parseLong(count) > 1000L) {
            return IbsResultResp.error(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.INVALID_PARAMS);
        }
        return transferLimitService.batchMock(Long.parseLong(count));
    }


}
