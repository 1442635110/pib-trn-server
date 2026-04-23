package com.pib.ibs.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.pib.ibs.common.interceptor.LoginInterceptor;

/**
 * @ClassName: MvcConfig
 * @Description: 类功能说明
 * @author user
 * @date 2026年4月23日 17:08:05
 * @version 1.0
 */
@Configuration
public class MvcConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LoginInterceptor())
                .addPathPatterns("/**")              // 拦截所有接口
                .excludePathPatterns(
                        "/user/login",                // 放行登录
                        "/user/logout",               // 放行退出
                        "/doc.html", "/swagger**",    // 放行swagger
                        "/webjars/**", "/v2/api-docs"
                );
    }
}
