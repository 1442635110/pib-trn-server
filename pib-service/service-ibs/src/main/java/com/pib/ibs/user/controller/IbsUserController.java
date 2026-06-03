package com.pib.ibs.user.controller;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pib.ibs.common.constant.IbsAuthErrConstant;
import com.pib.ibs.common.constant.IbsConstant;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.resp.IbsResultResp;
import com.pib.ibs.user.model.req.IbsUserRegisterReq;
import com.pib.ibs.user.model.req.IbsUserinfoReq;
import com.pib.ibs.user.model.vo.IbsUserAccountVo;
import com.pib.ibs.user.model.vo.IbsUserinfoVo;
import com.pib.ibs.user.service.IIbsUserService;
import com.pib.ibs.user.service.impl.UserQueryProducer;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * <p>
 * 用户信息表 前端控制器
 * </p>
 *
 * @author user
 * @since 2026-04-23
 */
@RestController
@RequestMapping("/user")
@Tag(name = "用户管理", description = "用户注册、用户个人信息修改和查询")
public class IbsUserController {

	@Autowired
	IIbsUserService userService;

	@Autowired
	private UserQueryProducer producer;

	@PostMapping("/register")
	public IbsResultResp<IbsUserAccountVo> register(@Valid @RequestBody IbsUserRegisterReq user) {
		return userService.registerUser(user);
	}

	/**
	 * 查询指定用户详情
	 */
	@GetMapping("/info/{UserId}")
	public IbsResultResp<IbsUserinfoVo> getUserById(@PathVariable("UserId") String userId) {
		if (StringUtils.isBlank(userId)) {
			return IbsResultResp.error(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.INVALID_PARAMS);
		}
		if (!StringUtils.isNumeric(userId)) {
			return IbsResultResp.error(IbsErrorCode.INVALID_PARAMS, IbsAuthErrConstant.INVALID_PARAMS);
		}
		return userService.selectById(Long.parseLong(userId));
	}

	/**
	 * 分页查询用户列表
	 */
	@PostMapping("/list")
	public IbsResultResp<Page<IbsUserinfoVo>> queryPage(@RequestBody IbsUserinfoReq query) {
		// 分页参数校验和默认值设置
		int pageNum = query.getPageNum() == null || query.getPageNum() <= 0 ? 1 : query.getPageNum();
		int pageSize = query.getPageSize() == null || query.getPageSize() <= 0 ? IbsConstant.PAGE_SIZE_DEFAULT
				: query.getPageSize();
		if (pageSize > IbsConstant.PAGE_SIZE_MAX) {
			pageSize = IbsConstant.PAGE_SIZE_MAX;
		}
		query.setPageNum(pageNum);
		query.setPageSize(pageSize);
		return userService.queryPage(query);
	}

	@PutMapping("/{userId}")
	@Operation(summary = "修改个人信息", description = "修改用户真实姓名、手机号、等基础信息")
	public IbsResultResp<IbsUserinfoVo> updateUserInfo(@PathVariable("userId") Long userId,
			@Valid @RequestBody IbsUserinfoReq req) {
		return userService.updateUserInfo(userId, req);
	}

	@GetMapping("/userwrapper")
	public IbsResultResp<List<IbsUserinfoVo>> getUserWrapper(@RequestParam(value = "username") String username) {
		return userService.getUserWrapper(username);
	}

	@GetMapping("/userlambdawrapper")
	public IbsResultResp<List<IbsUserinfoVo>> getUserLambdaWrapper(@RequestParam(value = "username") String username) {
		return userService.getUserLambdaWrapper(username);
	}

	@GetMapping("/phonestartpage")
	public IbsResultResp<Page<IbsUserinfoVo>> pagePhoneStart(@RequestParam(value = "pageNum") Integer pageNum,
			@RequestParam(value = "pageSize") Integer pageSize,
			@RequestParam(value = "phoneStart") Integer phoneStart) {
		return userService.pagePhoneStart(pageNum, pageSize, phoneStart);
	}

	@GetMapping("/useraccount")
	public IbsResultResp<List<IbsUserinfoVo>> getUserWithAccount(@RequestParam(value = "username") String username) {
		return userService.getUserWithAccount(username);
	}

	@GetMapping("/query/{userId}")
	public IbsResultResp<IbsUserinfoVo> queryUser(@PathVariable("userId") Long userId) {
		try {
			IbsUserinfoVo vo = producer.queryUserSync(userId, 5);
			return IbsResultResp.success(vo);
		} catch (Exception e) {
			return IbsResultResp.error(IbsErrorCode.SERVER_ERROR, e.getMessage());
		}
	}

}
