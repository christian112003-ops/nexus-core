package com.nexuscore.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI nexusCoreOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Nexus-Core API")
                        .description("Dynamic Rules & Notification Engine for Microservices\n\n" +
                                "**Architecture:** Hexagonal (Ports & Adapters) | **Pattern:** CQRS | " +
                                "**Runtime:** Java 21 Virtual Threads")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Nexus-Core")
                                .url("https://github.com/nexus-core"))
                        .license(new License().name("Apache 2.0")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local development")
                ));
    }
}
