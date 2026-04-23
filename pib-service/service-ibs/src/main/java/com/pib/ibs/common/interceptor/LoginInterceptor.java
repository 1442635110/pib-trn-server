package com.pib.ibs.common.interceptor;


import com.pib.ibs.common.utils.JwtUtil;
import com.pib.ibs.user.constant.IbsUserErrConstant;
import com.pib.ibs.common.err.IbsErrorCode;
import com.pib.ibs.common.resp.IbsResultResp;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * @ClassName: LoginInterceptor
 * @Description: 类功能说明
 * @author user
 * @date 2026年4月23日 17:08:50
 * @version 1.0
 */
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, 
                             HttpServletResponse response, 
                             Object handler) throws Exception {

        // 1. 从请求头拿 token
        String token = request.getHeader("token");

        // 2. 没有 token 或 token 无效/过期
        if (token == null || !JwtUtil.isValid(token)) {
            response.setContentType("application/json;charset=utf-8");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401

            IbsResultResp<Object> result = IbsResultResp.error(IbsErrorCode.TOKEN_EXPIRED, IbsUserErrConstant.USER_TOKEN_EXPIRED);
            new ObjectMapper().writeValue(response.getWriter(), result);

            return false;
        }

        return true;
    }
}
