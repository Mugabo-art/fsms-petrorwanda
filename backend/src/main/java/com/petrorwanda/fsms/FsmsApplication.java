package com.petrorwanda.fsms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * FsmsApplication — Main entry point for the modernized PetroRwanda FSMS.
 * This class initializes the Spring Boot context and starts the embedded Tomcat
 * server.
 */
@SpringBootApplication
public class FsmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(FsmsApplication.class, args);
    }

    /**
     * Configure CORS to allow the React frontend to communicate with the API.
     * Supports local dev ports such as 5173 and 4173.
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOriginPatterns("http://localhost:*")
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*");
            }
        };
    }
}
