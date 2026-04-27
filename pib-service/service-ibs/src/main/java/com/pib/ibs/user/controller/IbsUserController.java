package com.pib.ibs.user.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.pib.ibs.common.resp.IbsResultResp;
import com.pib.ibs.user.entity.IbsUserEntity;
import com.pib.ibs.user.service.IIbsUserService;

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
public class IbsUserController {

	@Autowired
	IIbsUserService userService;

	@PostMapping("/register")
	public IbsResultResp<Long> register(@RequestBody IbsUserEntity user) {
		return userService.registerUser(user);
	}

}
