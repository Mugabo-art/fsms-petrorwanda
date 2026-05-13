package com.petrorwanda.fsms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * FsmsApplication — Main entry point for the PetroRwanda FSMS.
 * Initialises the Spring Boot context and starts the embedded Tomcat server.
 * CORS is configured in WebConfig. Security is configured in SecurityConfig.
 */
@SpringBootApplication
public class FsmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(FsmsApplication.class, args);
    }
}
