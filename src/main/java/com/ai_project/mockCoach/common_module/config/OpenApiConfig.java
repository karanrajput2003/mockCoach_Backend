package com.ai_project.mockCoach.common_module.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    public static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI mockCoachOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("MockCoach API")
                        .version("v1")
                        .description("Backend API for the MockCoach mock interview platform"))
                // Adds the "Authorize" button: paste the accessToken from /signin (without the word "Bearer")
                .components(new Components().addSecuritySchemes(BEARER_SCHEME,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}