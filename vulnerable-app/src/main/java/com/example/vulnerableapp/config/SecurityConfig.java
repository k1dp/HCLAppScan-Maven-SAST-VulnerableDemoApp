package com.example.vulnerableapp.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * VULNERABILITY: Security Misconfiguration
 * - No Spring Security configured
 * - CORS allows all origins, all methods, all headers
 * - No CSRF protection
 * - No authentication/authorization on any endpoint
 */
@Configuration
public class SecurityConfig {

    private static final Logger logger = LogManager.getLogger(SecurityConfig.class);

    /**
     * VULNERABILITY: Security Misconfiguration - CORS wildcard
     * Allows any origin to make cross-origin requests including credentials
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                // VULNERABILITY: Wildcard CORS - allows any origin
                registry.addMapping("/**")
                        .allowedOrigins("*")               // VULNERABILITY: All origins allowed
                        .allowedMethods("*")               // VULNERABILITY: All HTTP methods
                        .allowedHeaders("*")               // VULNERABILITY: All headers
                        .exposedHeaders("*");              // VULNERABILITY: All headers exposed
                logger.warn("CORS configured to allow ALL origins - INSECURE!");
            }
        };
    }
}
