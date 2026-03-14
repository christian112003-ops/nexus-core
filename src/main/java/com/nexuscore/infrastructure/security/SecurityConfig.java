package com.nexuscore.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security configuration.
 *
 * For local development: all API endpoints are open.
 * Production: replace with JWT validation filter (JJWT dependency is already in pom.xml).
 *
 * To enable JWT in production:
 *  1. Add JwtAuthenticationFilter extends OncePerRequestFilter
 *  2. Add .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
 *  3. Restrict .requestMatchers("/api/rules/**").authenticated()
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Public: Swagger UI, Actuator, event ingestion (for external apps)
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/actuator/**",
                                "/api/events/**",
                                "/api/event-logs/stream"
                        ).permitAll()
                        // For now — open during development. Secure in production.
                        .anyRequest().permitAll()
                )
                .build();
    }
}
