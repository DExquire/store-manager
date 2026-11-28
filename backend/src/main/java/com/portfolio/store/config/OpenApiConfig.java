package com.portfolio.store.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI storeOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Store Manager API")
                .version("1.0.0")
                .description("REST API for managing retail stores, staffing, revenue and location metrics.")
                .license(new License().name("MIT")));
    }
}
