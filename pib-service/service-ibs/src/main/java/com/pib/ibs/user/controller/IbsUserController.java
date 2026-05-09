package com.pib.ibs.user.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pib.ibs.common.resp.IbsResultResp;
import com.pib.ibs.user.model.req.IbsUserRegisterReq;
import com.pib.ibs.user.model.vo.IbsUserAccountVo;
import com.pib.ibs.user.service.IIbsUserService;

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
@Tag(name = "用户管理", description = "用户注册、用户个人信息查询")
public class IbsUserController {

	@Autowired
	IIbsUserService userService;

	@PostMapping("/register")
	public IbsResultResp<IbsUserAccountVo> register(@Valid @RequestBody IbsUserRegisterReq user) {
		return userService.registerUser(user);
	}

}
