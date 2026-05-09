package com.pib.ibs.common.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class IbsSwaggerConfig {

	  @Bean
	public GroupedOpenApi authApi() {
		return GroupedOpenApi.builder()
				.group("auth")
				.pathsToMatch("/auth/**")
				.build();
	}

	@Bean
	public GroupedOpenApi loginApi() {
		return GroupedOpenApi.builder()
				.group("login")
				.pathsToMatch("/login/**")
				.build();
	}

	@Bean
	public GroupedOpenApi limitApi() {
		return GroupedOpenApi.builder()
				.group("limit")
				.pathsToMatch("/limit/**")
				.build();
	}

	@Bean
	public GroupedOpenApi allApi() {
		return GroupedOpenApi.builder()
				.group("all")
				.pathsToMatch("/**")
				.build();
	}
}
