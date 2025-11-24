package com.Lamicons.AuthAmsService.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@Slf4j
public class OpenAPIConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI authAmsServiceOpenAPI() {
        log.info("OpenAPIConfig :: authAmsServiceOpenAPI() :: initializing :: OpenAPI configuration with JWT support");
        
        // Security scheme for JWT
        SecurityScheme jwtSecurityScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("Enter JWT token received after authentication");

        // Security requirement
        SecurityRequirement jwtSecurityRequirement = new SecurityRequirement()
                .addList("Bearer Authentication");
        
        Server devServer = new Server();
        devServer.setUrl("http://localhost:" + serverPort);
        devServer.setDescription("Development Server");
        
        Contact contact = new Contact();
        contact.setEmail("support@lamicons.com");
        contact.setName("Lamicons Team");
        contact.setUrl("https://lamicons.com");
        
        License license = new License()
                .name("MIT License")
                .url("https://opensource.org/licenses/MIT");
        
        Info info = new Info()
                .title("Auth AMS Service API")
                .version("1.0.0")
                .contact(contact)
                .description("This API provides comprehensive education management system functionality including " +
                           "course management, batch management, student management, assessment tracking, " +
                           "attendance management, session management, and resource management. " +
                           "Authentication is required for most endpoints using JWT tokens.")
                .termsOfService("https://lamicons.com/terms")
                .license(license);
        
        OpenAPI openAPI = new OpenAPI()
                .info(info)
                .servers(List.of(devServer))
                .addSecurityItem(jwtSecurityRequirement)
                .components(new Components()
                        .addSecuritySchemes("Bearer Authentication", jwtSecurityScheme));
        
        log.info("OpenAPIConfig :: authAmsServiceOpenAPI() :: completed :: OpenAPI configuration with JWT support initialized successfully");
        return openAPI;
    }
}