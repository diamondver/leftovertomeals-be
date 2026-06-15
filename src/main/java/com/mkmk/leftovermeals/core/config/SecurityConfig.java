package com.mkmk.leftovermeals.core.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import org.springframework.http.HttpMethod;
import java.util.List;

/**
 * Spring Security configuration for the application.
 *
 * <p>This class defines a {@link SecurityFilterChain} bean that:
 * <ul>
 *   <li>Disables CSRF protection because the application uses token-based authentication (JWT).</li>
 *   <li>Configures the application to be stateless (no HTTP session cookies).</li>
 *   <li>Exposes public endpoints that do not require authentication (login and signup endpoints and the root path).</li>
 *   <li>Requires authentication for any other request.</li>
 *   <li>Registers a custom {@code JwtAuthenticationFilter} (injected via the constructor) to validate JWTs
 *       before Spring Security's standard username/password authentication filter runs.</li>
 * </ul>
 * <p>
 * Notes and operational details:
 * <ul>
 *   <li>The class is annotated with {@code @EnableWebSecurity} to enable Spring Security integration.</li>
 *   <li>The {@link SecurityFilterChain} bean is ordered with {@link Ordered#HIGHEST_PRECEDENCE} to ensure
 *       this chain is evaluated early when multiple security filter chains exist in the application.</li>
 *   <li>The JWT filter is inserted with {@link #addFilterBefore(org.springframework.web.filter.GenericFilterBean, Class)}
 *       so token validation happens prior to standard Spring Security authentication processing.</li>
 *   <li>Public paths are declared explicitly. If you add more public endpoints (e.g., health checks or static
 *       resources), add them to the {@code requestMatchers(...).permitAll()} list.</li>
 * </ul>
 * <p>
 * Security recommendations (documentation only):
 * <ul>
 *   <li>Keep the list of public endpoints minimal and explicit.</li>
 *   <li>If the application exposes different API segments with different security requirements, consider
 *       creating multiple {@link SecurityFilterChain} beans with path-specific matchers instead of a single
 *       global chain.</li>
 *   <li>Ensure {@code JwtAuthenticationFilter} correctly sets authorities on the authentication token when
 *       role-based access is required by downstream code (this configuration currently uses empty authorities
 *       but enforces authentication existence).</li>
 * </ul>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * Constructor injection of the JWT authentication filter.
     *
     * @param jwtAuthenticationFilter filter responsible for extracting and validating JWTs from requests
     */
    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    /**
     * Configure the security filter chain for HTTP requests.
     * <p>
     * Behavior:
     * <ol>
     *   <li>Disable CSRF protection (suitable for stateless token-based APIs).</li>
     *   <li>Set session management to STATELESS to avoid server-side HTTP sessions.</li>
     *   <li>Allow anonymous access to the authentication endpoints and the root path.</li>
     *   <li>Require authentication for any other request.</li>
     *   <li>Insert the {@code jwtAuthenticationFilter} before Spring Security's {@code UsernamePasswordAuthenticationFilter}
     *       to ensure tokens are validated early and the SecurityContext is populated for downstream processing.</li>
     * </ol>
     *
     * @param http the {@link HttpSecurity} to configure
     * @return a built {@link SecurityFilterChain} instance
     * @throws Exception if configuration of the HttpSecurity fails
     */
    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable) // Token based, safe from CSRF
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // No state cookies
                .authorizeHttpRequests(auth -> auth
                        // Allow CORS preflight requests from all endpoints without authentication
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/api/auth/login", "/api/auth/signup").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/recipes", "/api/recipes/**").permitAll()
                        .requestMatchers("/").permitAll()
                        .anyRequest().authenticated()
                )
                // Insert the custom JWT validation filter before Spring Security's username/password filter.
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Configure CORS to allow Nuxt frontend development servers.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("http://localhost:[*]", "http://127.0.0.1:[*]")); // Allow any localhost port (Nuxt dev)
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Cache-Control"));
        configuration.setExposedHeaders(List.of("Authorization"));
        configuration.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
