package com.pib.ibs.common.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class IbsSwaggerConfig {

	  @Bean
	    public GroupedOpenApi loginApi() {
	        return GroupedOpenApi.builder()
	                .group("auth")
	                .pathsToMatch("/**", "/ibs/**")
	                .build();
	    }
}
