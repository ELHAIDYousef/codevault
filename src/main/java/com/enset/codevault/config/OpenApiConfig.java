package com.enset.codevault.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * @author ELHAID Yousef
 **/
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("CodeVault API")
                        .description("""
                                Personal code snippet manager with JWT + OAuth2 security.
                                
                                **Authentication:** Use POST /api/auth/login to get an access token,
                                then click the Authorize button and enter: Bearer {your_token}
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("ELHAID Yousef")
                                .url("https://github.com/ELHAIDYousef")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local dev")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .name("bearerAuth")
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Paste your access token from POST /api/auth/login")));
    }
}