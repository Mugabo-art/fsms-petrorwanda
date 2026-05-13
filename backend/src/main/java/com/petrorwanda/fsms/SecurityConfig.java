package com.petrorwanda.fsms;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * SecurityConfig — Spring Security configuration.
 *
 * <p>Secures all API endpoints so that only authenticated sessions
 * can access protected resources. The login endpoint is explicitly
 * permitted without authentication so users can obtain a session.
 *
 * <p>Session-based authentication is used (stateful) which is
 * appropriate for this application's architecture. The frontend
 * stores auth state in Zustand/localStorage and sends credentials
 * once via POST /api/auth/login.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF — the frontend is a separate SPA origin
            .csrf(csrf -> csrf.disable())

            // Session management — use IF_REQUIRED (default stateful sessions)
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))

            // Authorization rules
            .authorizeHttpRequests(auth -> auth
                // Login endpoint is public — no session required
                .requestMatchers("/api/auth/login").permitAll()
                // All other API endpoints require an authenticated session
                .requestMatchers("/api/**").authenticated()
                // Allow everything else (static resources, actuator, etc.)
                .anyRequest().permitAll()
            )

            // Disable the default Spring Security login form — we use our own
            .formLogin(form -> form.disable())

            // Return 401 JSON instead of redirecting to a login page
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(401);
                    response.setContentType("application/json");
                    response.getWriter().write("{\"error\":\"Unauthorized. Please log in.\"}");
                })
            );

        return http.build();
    }
}
