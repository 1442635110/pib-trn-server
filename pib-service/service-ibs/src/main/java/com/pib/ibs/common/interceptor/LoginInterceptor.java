package com.pib.ibs.common.interceptor;

import com.pib.ibs.common.util.JwtUtil;
import com.pib.ibs.common.util.UserContext;
import com.pib.ibs.common.constant.IbsAuthErrConstant;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.model.dto.LoginUserDto;
import com.pib.ibs.common.resp.IbsResultResp;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class LoginInterceptor implements HandlerInterceptor {

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
			throws Exception {

		String token = request.getHeader("token");
//        String uri = request.getRequestURI();

		// 无token / 无效token
		if (token == null || !JwtUtil.isValid(token)) {
			response.setContentType("application/json;charset=utf-8");
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

			IbsResultResp<Object> result = IbsResultResp.error(IbsErrorCode.TOKEN_EXPIRED,
					IbsAuthErrConstant.USER_TOKEN_EXPIRED);
			new ObjectMapper().writeValue(response.getWriter(), result);
			return false;
		}

		Long userId = JwtUtil.getUserId(token);
		Integer userType = JwtUtil.getUserType(token);
		String username = JwtUtil.getUsername(token);

		LoginUserDto loginUser = new LoginUserDto();
		loginUser.setUserId(userId);
		loginUser.setUserType(userType);
		loginUser.setUsername(username);           

		UserContext.setLoginUser(loginUser);

//        if (uri.startsWith("/admin/")) {
//            if (!Integer.valueOf(1).equals(userType)) {
//                throw new BizException("无管理员权限");
//            }
//        }

		return true;
	}

	// 清除ThreadLocal，防止内存泄漏
	@Override
	public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
			Exception ex) {
		UserContext.clear();
	}
}