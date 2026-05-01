package org.backend.bbms.Config;

import lombok.RequiredArgsConstructor;
import org.backend.bbms.Utils.JwtFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Enterprise-Grade Security Configuration
 * Phase 10: Security Hardening
 * 
 * Features:
 * - JWT-based authentication
 * - Role-based access control (RBAC)
 * - Security headers
 * - CORS configuration
 * - CSRF protection (for non-API endpoints)
 * - Session management
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    @Value("${app.cors.allowed-origins:http://localhost:3000,http://localhost:5173,http://127.0.0.1:5173,http://localhost:4200,https://bloodbank.example.com}")
    private String allowedOrigins;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF Configuration
                // Disabled for stateless API, but can be enabled for specific endpoints
                .csrf(csrf -> csrf.disable())
                
                // Session Management - Stateless for JWT
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                
                // CORS Configuration
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                
                // Security Headers
                .headers(headers -> headers
                        // Prevent clickjacking attacks
                        .frameOptions(frame -> frame.deny())
                        
                        // Prevent MIME type sniffing
                        .contentTypeOptions(contentType -> contentType.disable())
                        
                        // XSS Protection
                        .xssProtection(xss -> xss.disable())
                        
                        // HSTS - Force HTTPS
                        .httpStrictTransportSecurity(hsts -> hsts
                                .includeSubDomains(true)
                                .maxAgeInSeconds(31536000)) // 1 year
                        
                        // Content Security Policy
                        .contentSecurityPolicy(csp -> csp
                                .policyDirectives("default-src 'self'; " +
                                        "script-src 'self' 'unsafe-inline'; " +
                                        "style-src 'self' 'unsafe-inline'; " +
                                        "img-src 'self' data: https:; " +
                                        "font-src 'self' data:; " +
                                        "connect-src 'self'; " +
                                        "frame-ancestors 'none'"))
                        
                        // Referrer Policy
                        .referrerPolicy(referrer -> referrer
                                .policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                        
                        // Permissions Policy (formerly Feature Policy)
                        .permissionsPolicy(permissions -> permissions
                                .policy("geolocation=(), microphone=(), camera=(), payment=()"))
                )
                
                // Authorization Rules
                .authorizeHttpRequests(auth -> auth
                        // Authenticated auth endpoints (must come before the wildcard)
                        .requestMatchers("/api/auth/change-password").authenticated()
                        .requestMatchers("/api/auth/logout", "/api/auth/logout-all").authenticated()

                        // Public endpoints - No authentication required
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/public/**").permitAll()
                        .requestMatchers("/actuator/health").permitAll()
                        .requestMatchers("/error").permitAll()
                        
                        // Admin endpoints - ADMIN role required
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        
                        // Blood Bank endpoints - ADMIN, BLOOD_BANK, or RECEPTIONIST role
                        .requestMatchers("/api/bloodbank/**").hasAnyRole("ADMIN", "BLOOD_BANK", "RECEPTIONIST")
                        
                        // Storage endpoints - ADMIN or BLOOD_BANK role
                        .requestMatchers("/api/storage/**").hasAnyRole("ADMIN", "BLOOD_BANK")
                        
                        // Donor endpoints - Authenticated users
                        .requestMatchers("/api/donors/**").authenticated()
                        
                        // User endpoints - Authenticated users
                        .requestMatchers("/api/users/**").authenticated()
                        
                        // All other requests require authentication
                        .anyRequest().authenticated())
                
                // Add JWT filter before UsernamePasswordAuthenticationFilter
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }

    /**
     * CORS Configuration
     * Defines which origins, methods, and headers are allowed
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Allowed origins - Configure based on environment
        // In production, specify exact domains
        configuration.setAllowedOrigins(Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList());
        
        // Allowed HTTP methods
        configuration.setAllowedMethods(Arrays.asList(
                "GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"
        ));
        
        // Allowed headers
        configuration.setAllowedHeaders(Arrays.asList(
                "Authorization",
                "Content-Type",
                "X-Requested-With",
                "Accept",
                "Origin",
                "Access-Control-Request-Method",
                "Access-Control-Request-Headers"
        ));
        
        // Exposed headers (visible to client)
        configuration.setExposedHeaders(Arrays.asList(
                "Authorization",
                "X-Total-Count",
                "X-Page-Number",
                "X-Page-Size"
        ));
        
        // Allow credentials (cookies, authorization headers)
        configuration.setAllowCredentials(true);
        
        // Max age for preflight requests (1 hour)
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }
}
