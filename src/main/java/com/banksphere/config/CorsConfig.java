package com.banksphere.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Value("${app.cors.allowedOrigins:http://localhost:4200}")
    private String[] allowedOrigins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("""
                        http://localhost:8087""")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH" ,"OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .exposedHeaders("Location","Content-Disposition")
                .maxAge(3600);
    }
}