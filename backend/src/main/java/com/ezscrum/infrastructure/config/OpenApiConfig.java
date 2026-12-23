package com.ezscrum.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {

    public static final String BEARER_AUTH_SCHEME = "bearerAuth";
    public static final String BASIC_AUTH_SCHEME = "basicAuth";

    @Bean
    public OpenAPI ezScrumOpenAPI(
            SystemProperties systemProperties,
            @Value("${ezscrum.security.basic-auth-enabled:false}") boolean basicAuthEnabled) {
        Components components = new Components()
                .addSecuritySchemes(BEARER_AUTH_SCHEME, new SecurityScheme()
                        .name(BEARER_AUTH_SCHEME)
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT"));

        OpenAPI openAPI = new OpenAPI()
                .info(new Info()
                        .title("ezScrum REST API")
                        .version(systemProperties.getVersion())
                        .description("ezScrum v2 REST API Service (Java 25 LTS + Spring Boot 4)"))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_AUTH_SCHEME))
                .components(components);

        if (basicAuthEnabled) {
            components.addSecuritySchemes(BASIC_AUTH_SCHEME, new SecurityScheme()
                    .name(BASIC_AUTH_SCHEME)
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("basic"));
            openAPI.addSecurityItem(new SecurityRequirement().addList(BASIC_AUTH_SCHEME));
        }

        return openAPI;
    }
}
