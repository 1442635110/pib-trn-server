package com.pib.ibs.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.pib.ibs.auth.interceptor.LoginInterceptor;

/**
 * @ClassName: MvcConfig
 * @Description: 拦截器配置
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
                        "/auth/admin/login",                
                        "/auth/user/login",
                        "/login/admin",
                        "/doc.html", "/swagger**",    
                        "/",
                        "/page/**",
                        "/logo/**",
                        "/background/**",
                        "/css/**",
                        "/js/**",
                        "/v3/api-docs/**",
                        "/webjars/**", "/v2/api-docs"
                );
    }
}
