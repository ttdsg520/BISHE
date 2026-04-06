package com.poplar.germplasm.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    /**
     * 注册 JWT 方案，便于在 Swagger UI 中点击 Authorize 填入 token；
     * 不在全局强制，避免登录接口被误标为需先登录。
     */
    @Bean
    public OpenAPI poplarOpenAPI() {
        final String scheme = "bearer-jwt";
        return new OpenAPI()
                .info(new Info()
                        .title("杨树种质资源信息管理系统 API")
                        .description("REST 接口说明。调试需登录接口时：先调用 /api/auth/login，将返回的 token 填入右上角 Authorize（Bearer）。")
                        .version("1.0.0")
                        .contact(new Contact().name("毕业设计演示")))
                .components(new Components().addSecuritySchemes(scheme,
                        new SecurityScheme()
                                .name("Authorization")
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
