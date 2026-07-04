package com.goatedairlines.v2.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI/Swagger metadata, including the "Authorize" button configuration
 * for JWT bearer tokens so protected endpoints can be exercised directly
 * from Swagger UI at {@code /swagger.html}.
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI goatedAirlinesOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Goated Airlines API")
                        .description("""
                                REST API for Goated Airlines v2.0 - flight search, seat selection,
                                booking, payment, and ticketing. Re-platformed from the Version 1.0
                                console application onto Spring Boot; all endpoints except
                                registration, login, and this documentation require a Bearer JWT
                                obtained from POST /api/auth/login.
                                """)
                        .version("2.0.0")
                        .contact(new Contact().name("Goated Airlines Engineering")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }

}
