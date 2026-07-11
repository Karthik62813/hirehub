package com.hirehub.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures Swagger UI (http://localhost:8080/swagger-ui.html).
 *
 * The security scheme below adds an "Authorize" button to Swagger so you can paste your
 * JWT once and have it sent as "Authorization: Bearer <token>" on every request.
 */
@Configuration
public class OpenApiConfig {

    private static final String SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI hireHubOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("HireHub API")
                        .version("v1")
                        .description("Recruitment / Applicant Tracking System — Spring Boot backend"))
                .addSecurityItem(new SecurityRequirement().addList(SCHEME_NAME))
                .components(new Components().addSecuritySchemes(SCHEME_NAME,
                        new SecurityScheme()
                                .name(SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
