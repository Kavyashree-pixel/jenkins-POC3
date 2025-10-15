package com.example.ems.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class OpenApiConfig {

    private static final String BEARER = "bearerAuth";

    @Bean
    public OpenAPI api() {
        return new OpenAPI()
                .info(new Info().title("EMS API").version("v1"))
                // 👇 Global requirement so every operation will carry the JWT from Authorize
                .addSecurityItem(new SecurityRequirement().addList(BEARER))
                .components(new Components().addSecuritySchemes(
                        BEARER,
                        new SecurityScheme()
                                .name(BEARER)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                ));
    }

    @Bean
    public GroupedOpenApi apiGroupAll() {
        return GroupedOpenApi.builder()
                .group("all")
                .packagesToScan("com.example.ems")
                .pathsToMatch("/**")
                .build();
    }

    @Bean
    public GroupedOpenApi apiGroupCore() {
        return GroupedOpenApi.builder()
                .group("core")
                .packagesToScan("com.example.ems.controller")
                .pathsToMatch("/api/**")
                .build();
    }

    @Bean
    public GroupedOpenApi apiGroupAuth() {
        return GroupedOpenApi.builder()
                .group("auth")
                .packagesToScan("com.example.ems.controller")
                .pathsToMatch( "/api/auth/**")
                .build();
    }
}
