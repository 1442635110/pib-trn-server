package com.pib.common.swagger;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
@EnableConfigurationProperties(AmsSwaggerConfigProperties.class)
public class AmsSwaggerConfig {

    private final AmsSwaggerConfigProperties smsSwaggerConfigProperties;

    public AmsSwaggerConfig(@Qualifier("amsSwaggerConfigProperties") AmsSwaggerConfigProperties smsSwaggerConfigProperties) {
        this.smsSwaggerConfigProperties = smsSwaggerConfigProperties;
    }

    private static final String TOKEN_HEADER = "Authorization";


    /**
     * 创建并配置OpenAPI对象，用于定义REST API的接口信息。
     * <p>
     * 该方法通过读取配置属性来设置API的基本信息（如标题、版本、描述），
     * 并配置安全方案（如API密钥和JWT令牌）以及全局安全要求。
     *
     * @return 配置完成的OpenAPI对象
     */
    @Bean
    public OpenAPI createRestApi() {
        return new OpenAPI()
                .components(
                        new Components().addSecuritySchemes(TOKEN_HEADER,
                                        new SecurityScheme().type(SecurityScheme.Type.HTTP)
                                                .scheme("bearer")
                                                .bearerFormat("JWT"))
                                .addParameters(TOKEN_HEADER,
                                        new Parameter()
                                                .in("header")
                                                .schema(new StringSchema())
                                                .name(TOKEN_HEADER)))
                .info(new Info()    // 设置API基本信息：标题、版本和描述
                        .title(smsSwaggerConfigProperties.getApiTitle())
                        .version(smsSwaggerConfigProperties.getApiVersion())
                        .contact(new Contact().name(smsSwaggerConfigProperties.getApiContact()))
                        .description(smsSwaggerConfigProperties.getApiDescription()))
                // 设置全局安全要求
                .security(security());
    }


    /**
     * 构造并返回一个包含安全要求的列表。
     * 该方法创建一个SecurityRequirement对象，并为其添加一个键值对，
     * 其中键和值均为TOKEN_HEADER常量。然后将该对象放入列表中并返回。
     *
     * @return 包含单个SecurityRequirement对象的列表，该对象定义了TOKEN_HEADER的安全要求。
     */
    private List<SecurityRequirement> security() {
        SecurityRequirement key = new SecurityRequirement();
        key.addList(TOKEN_HEADER, TOKEN_HEADER);
        List<SecurityRequirement> list = new ArrayList<>();
        list.add(key);
        return list;
    }

}
