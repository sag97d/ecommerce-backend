package com.codewithmosh.store.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        // This tells Swagger that our API uses JWT Bearer tokens
        // So the Swagger UI will show an "Authorize" button
        // where you can paste your token and test protected endpoints
        return new OpenAPI()
                .info(new Info()
                        .title("Store API")
                        .description("E-commerce backend built with Spring Boot")
                        .version("1.0.0"))
                .addSecurityItem(new SecurityRequirement()
                        .addList("Bearer Authentication"))
                .components(new Components()
                        .addSecuritySchemes("Bearer Authentication",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")));
    }
}

// Just for self-learning purpose:
/*
What is Swagger and WHY does it matter?

Right now if someone wants to use your API they have to guess what endpoints exist. Swagger automatically generates a beautiful webpage that documents all your endpoints.

It looks like this — a webpage at http://localhost:8080/swagger-ui.html where anyone can:

See all your endpoints
See what request body each endpoint needs
Actually test the API from the browser — no Postman needed!
 */