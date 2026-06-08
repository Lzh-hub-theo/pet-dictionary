package com.theo.cn.petdictionary.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("校园宠物图鉴系统 API")
                        .description("校园流浪动物图鉴管理系统后端接口文档")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Theo")
                                .email("theo@cn.com")));
    }
}
