package com.clothingstore.framework.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI clothingStoreOpenApi() {
        return new OpenAPI().info(new Info()
                .title("clothing-store API")
                .version("1.0.0")
                .description("扫码登录验证项目的后端接口"));
    }
}
