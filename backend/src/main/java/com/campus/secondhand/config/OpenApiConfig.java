package com.campus.secondhand.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("校园二手交易平台 API")
                .version("1.0.0")
                .description("买家 H5 与卖家 PC 后台共用的后端接口文档"));
    }
}
