package com.banksphere.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("BankSphere API")
                        .version("1.0.0")
                        .description("API REST de la plateforme bancaire BankSphere - TP Final Spring Framework")
                        .contact(new Contact()
                                .name("Essolakina")
                                .email("votre.email@exemple.com")))

                // Configuration de la sécurité par cookie JWT
                .components(new Components()
                        .addSecuritySchemes("jwt-cookie", new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.COOKIE)
                                .name("jwt-token")                    // Nom exact du cookie
                                .description("Cookie JWT d'authentification (HttpOnly)")))

                // Applique la sécurité par défaut sur tous les endpoints
                .addSecurityItem(new SecurityRequirement().addList("jwt-cookie"));
    }

    @Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                .group("banksphere-public")
                .pathsToMatch("/api/**")
                .build();
    }
}