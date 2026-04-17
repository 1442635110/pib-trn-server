package com.pib.common.swagger;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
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

}
