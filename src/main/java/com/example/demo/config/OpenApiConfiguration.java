package com.example.demo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI employeeApiDocumentation() {
        return new OpenAPI()
                .info(new Info()
                        .title("Employee CRUD API")
                        .description("REST API for managing employees with PostgreSQL persistence.")
                        .version("1.0.0"));
    }
}
