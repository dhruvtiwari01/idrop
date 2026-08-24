package com.idrop.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI idropOpenApi() {
        return new OpenAPI().info(new Info()
                .title("iDrop Intelligent Delivery Platform API")
                .version("1.0.0")
                .description("Production-ready APIs for auth, assignment, tracking, analytics, AI, simulation, and rider workflows."));
    }
}
