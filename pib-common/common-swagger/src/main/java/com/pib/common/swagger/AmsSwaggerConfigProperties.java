package com.pib.common.swagger;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "sms.swagger.info")
public class AmsSwaggerConfigProperties {

    // swagger配置-api标题
    private String apiTitle;

    // swagger配置-api版本
    private String apiVersion;

    // swagger配置-api描述
    private String apiDescription;

    // swagger配置-api联系人
    private String apiContact;

	public String getApiTitle() {
		return apiTitle;
	}

	public void setApiTitle(String apiTitle) {
		this.apiTitle = apiTitle;
	}

	public String getApiVersion() {
		return apiVersion;
	}

	public void setApiVersion(String apiVersion) {
		this.apiVersion = apiVersion;
	}

	public String getApiDescription() {
		return apiDescription;
	}

	public void setApiDescription(String apiDescription) {
		this.apiDescription = apiDescription;
	}

	public String getApiContact() {
		return apiContact;
	}

	public void setApiContact(String apiContact) {
		this.apiContact = apiContact;
	}
    
}
