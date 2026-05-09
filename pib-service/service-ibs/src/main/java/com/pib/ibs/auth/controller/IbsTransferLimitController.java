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
import com.pib.ibs.auth.service.IIbsAuthLoginService;
import com.pib.ibs.auth.service.IIbsTransferLimitConfigService;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.exception.IbsBusinessException;
import com.pib.ibs.common.resp.IbsResultResp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@Tag(name = "基础配置",description = "转账限额配置")
@Validated
@RestController
@RequestMapping("/api/v1")
public class IbsTransferLimitController {

    private static final Logger log = LoggerFactory.getLogger(IbsTransferLimitController.class);

    @Autowired
    private IIbsTransferLimitConfigService transferLimitService;

    @Autowired
    private IIbsAuthLoginService ibsAuthLoginService;

    /**
     * 分也搜索查询限额设定列表
     *
     * @param query 查询条件
     * @return 查询结果
     */
//    @PostMapping("/configs")
//    @ResponseBody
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
     * 分也搜索查询限额设定列表
     *
     * @param pageNum
     * @param pageSize
     * @return 查询结果
     */
    @GetMapping("/configs")
    @Operation(summary = "配置列表查询",description = "转账限制配置列表查询",security = @SecurityRequirement(name = "Authorization"))
    @ResponseBody
    public IbsResultResp<IbsTransferLimitConfigDto> listConfigs(
            @Min(value = 1,message = "页面不能小于1")
            @RequestParam(name = "pageNum", defaultValue = "1") int pageNum,
            @Min(value = 1,message = "每页大小不能小于1")
            @Max(value = 10,message = "每页大小不能大于10")
            @RequestParam(name = "pageSize", defaultValue = "10") int pageSize) {
        log.info("分页查询限额配置，pageNum: {}, pageSize: {}", pageNum, pageSize);
        Page<IbsTransferLimitConfigDto> page = new Page<>(pageNum, pageSize);
        return transferLimitService.queryByPage(page);
    }


    /**
     * 查询指定账户的限额设定
     *
     * @param configId 限额设定记录ID
     * @return 限额设定详情
     */
    @GetMapping("/configs/{configId}")
    @Operation(summary = "配置详情查询",description = "指定配置id查询详情",security = @SecurityRequirement(name = "Authorization"))
    @ResponseBody
    public IbsResultResp<IbsTransferLimitConfigEntity> getConfig(@Pattern (regexp = "^([1-9][0-9]{18})$") @PathVariable("configId") String configId) {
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
    @PutMapping("/configs")
    @Operation(summary = "配置更新",description = "转账限制配置更新",security = @SecurityRequirement(name = "Authorization"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "成功"),
            @ApiResponse(responseCode = "400", description = "参数出错")
    })
    @ResponseBody
    public IbsResultResp<Object> updateConfig(@Valid @RequestBody IbsTransferLimitChangeReq req) {
        if (req == null) {
            throw new IbsBusinessException(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.INVALID_PARAMS);
        }

        if (StringUtils.isBlank(req.getUsername()) || StringUtils.isBlank(req.getPassword())) {
            throw new IbsBusinessException(IbsErrorCode.NOT_LOGIN_WITH_ADMIN, IbsAuthErrConstant.NOT_LOGIN_WITH_ADMIN);
        }

        IbsLoginReq loginReq = new IbsLoginReq();
        loginReq.setUsername(req.getUsername());
        loginReq.setPassword(req.getPassword());
        loginReq.setSuperAdmin("1");
        IbsResultResp<Object> loginResp = ibsAuthLoginService.login(loginReq);
        if (loginResp == null || loginResp.getCode() != IbsErrorCode.SUCCESS.getCode()) {
            log.warn("管理员二次验证失败，username: {}", req.getUsername());
            throw new IbsBusinessException(IbsErrorCode.NOT_LOGIN_WITH_ADMIN,IbsAuthErrConstant.NOT_LOGIN_WITH_ADMIN);
        }
        log.info("管理员二次验证成功，username: {}", req.getUsername());

        try {
            return transferLimitService.limitConfigUpdate(req);
        } catch (Exception e) {
            throw e;
        }
    }

//    @PatchMapping("/configs/{configId}")
//    @Operation(summary = "配置部分更新",description = "转账限制配置部分更新",security = @SecurityRequirement(name = "Authorization"))
//    public IbsResultResp<Object> patchConfig(@Pattern (regexp = "^([1-9][0-9]{18})$") @PathVariable("configId") String configId, @RequestBody Map<String, Object> updates) {
//        return null;
//    }


    /**
     * 初始化指定账户限额设定
     *
     * @param req 初始条件
     * @return 更新结果
     */
    @PostMapping("/configs")
    @Operation(summary = "配置创建",description = "初始化转账限制配置",security = @SecurityRequirement(name = "Authorization"))
    @ResponseBody
    public IbsResultResp<Object> createConfig(@Valid @RequestBody IbsTransferLimitChangeReq req) {
        if (req == null) {
            throw new IbsBusinessException(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.INVALID_PARAMS);
        }

        if (StringUtils.isBlank(req.getUsername()) || StringUtils.isBlank(req.getPassword())) {
            throw new IbsBusinessException(IbsErrorCode.NOT_LOGIN_WITH_ADMIN, IbsAuthErrConstant.NOT_LOGIN_WITH_ADMIN);
        }

        IbsLoginReq loginReq = new IbsLoginReq();
        loginReq.setUsername(req.getUsername());
        loginReq.setPassword(req.getPassword());
        loginReq.setSuperAdmin("1");
        IbsResultResp<Object> loginResp = ibsAuthLoginService.login(loginReq);
        if (loginResp == null || loginResp.getCode() != IbsErrorCode.SUCCESS.getCode()) {
            log.warn("管理员二次验证失败，username: {}", req.getUsername());
            throw new IbsBusinessException(IbsErrorCode.NOT_LOGIN_WITH_ADMIN,IbsAuthErrConstant.NOT_LOGIN_WITH_ADMIN);
        }
        log.info("管理员二次验证成功，username: {}", req.getUsername());

        try {
            return transferLimitService.limitConfigInit(req);
        } catch (Exception e) {
            throw e;
        }
    }

    /**
     * 根据主键ID删除限额设置
     *
     * @param configId 限额设定记录ID
     * @return 删除结果
     */
    @DeleteMapping("/configs/{configId}")
    @Operation(summary = "配置删除",description = "指定配置id删除",security = @SecurityRequirement(name = "Authorization"))
    @ResponseBody
    public IbsResultResp<Object> deleteConfig(@Pattern (regexp = "^([1-9][0-9]{18})$") @PathVariable("configId") String configId) {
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

//    @PostMapping("/configs/mock")
//    @ResponseBody
    public IbsResultResp<Object> batchMock(@RequestParam("accountNum") String accountNum) {
        if (StringUtils.isBlank(accountNum)) {
            return IbsResultResp.error(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.INVALID_PARAMS);
        }
        if (!StringUtils.isNumeric(accountNum)) {
            return IbsResultResp.error(IbsErrorCode.INPUT_NOT_NUMBER, IbsAuthErrConstant.INPUT_NOT_NUMBER);
        }
        if (Long.parseLong(accountNum) > 1000L) {
            return IbsResultResp.error(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.INVALID_PARAMS);
        }
        return transferLimitService.batchMock(Long.parseLong(accountNum));
    }


}
