package org.example.quadlingo.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI quadLingoOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("QuadLingo API")
                        .version("1.0.0")
                        .description("API for learning Kazakh: lessons, vocabulary, progress, grammar, review, speaking practice, games, profiles, and administrator tools. Most endpoints require a signed-in session; write requests also require the X-CSRF-TOKEN header."))
                .components(new Components()
                        .addSecuritySchemes("sessionCookie", new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.COOKIE)
                                .name("JSESSIONID")
                                .description("Spring Security session cookie from a signed-in QuadLingo session."))
                        .addSecuritySchemes("csrfToken", new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name("X-CSRF-TOKEN")
                                .description("CSRF token returned by authenticated GET API endpoints.")));
    }
}
