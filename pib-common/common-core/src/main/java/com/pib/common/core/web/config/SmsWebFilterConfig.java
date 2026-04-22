package com.pib.common.core.web.config;

import com.pib.common.core.web.filter.SmsVariableThreadLocalFilter;
import com.pib.common.core.web.filter.SmsHttpFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

@Configuration
public class SmsWebFilterConfig {

    @Bean
    public FilterRegistrationBean<SmsHttpFilter> smsHttpFilterRegistrationBean() {
        FilterRegistrationBean<SmsHttpFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new SmsHttpFilter());
        registrationBean.addUrlPatterns("/*");
        registrationBean.setName("SmsHttpFilter");
        registrationBean.setOrder(Ordered.HIGHEST_PRECEDENCE + 1);
        return registrationBean;
    }

    @Bean
    public FilterRegistrationBean<SmsVariableThreadLocalFilter> variableThreadLocalFilterRegistration() {
        FilterRegistrationBean<SmsVariableThreadLocalFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(new SmsVariableThreadLocalFilter());
        registrationBean.addUrlPatterns("/*");
        registrationBean.setName("SmsVariableThreadLocalFilter");
        registrationBean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registrationBean;
    }


}
