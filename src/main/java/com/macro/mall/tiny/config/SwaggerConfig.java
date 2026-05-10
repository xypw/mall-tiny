package com.macro.mall.tiny.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger API文档相关配置（Spring Boot 3.x + Springdoc）
 * Created by macro on 2018/4/26.
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("mall-tiny项目骨架")
                        .description("mall-tiny项目骨架相关接口文档")
                        .version("1.0")
                        .contact(new Contact()
                                .name("macro")
                                .email("")
                                .url(""))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")));
    }
}
