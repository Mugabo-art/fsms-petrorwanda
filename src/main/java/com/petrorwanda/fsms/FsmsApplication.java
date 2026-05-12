package com.petrorwanda.fsms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * FsmsApplication — Main entry point for the modernized PetroRwanda FSMS.
 * This class initializes the Spring Boot context and starts the embedded Tomcat server.
 */
@SpringBootApplication
public class FsmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(FsmsApplication.class, args);
    }

    /**
     * Configure CORS to allow the React frontend (port 5173) to communicate with the API.
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins("http://localhost:5173")
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*");
            }
        };
    }
}
