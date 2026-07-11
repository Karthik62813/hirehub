package com.hirehub.config;

import com.hirehub.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * The heart of Spring Security configuration.
 *
 * Key ideas to be able to explain in an interview:
 *  - STATELESS sessions: we don't use HTTP sessions/cookies; every request carries a JWT.
 *  - We disable CSRF because CSRF protection is for cookie-based sessions, not bearer tokens.
 *  - The "SecurityFilterChain" bean defines which URLs are public vs protected.
 *  - @EnableMethodSecurity turns on @PreAuthorize("hasRole('RECRUITER')") on service/controller methods.
 */
@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth
                    // Public endpoints:
                    .requestMatchers(
                            "/api/auth/**",                    // register + login
                            "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", // API docs
                            "/h2-console/**",                  // dev DB console
                            "/actuator/health",                // health check
                            "/ws/**"                           // websocket handshake
                    ).permitAll()
                    // Anyone can browse/search jobs (GET), but posting requires auth:
                    .requestMatchers(HttpMethod.GET, "/api/jobs/**").permitAll()
                    // Everything else needs a valid JWT:
                    .anyRequest().authenticated()
            )
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // Our JWT filter runs before Spring's built-in username/password filter:
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        // Allow the H2 console to render inside a frame (dev only).
        http.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }

    // NOTE: we deliberately do NOT declare an AuthenticationProvider bean.
    // Because we expose a UserDetailsService bean (CustomUserDetailsService) AND a
    // PasswordEncoder bean, Spring Security auto-configures a DaoAuthenticationProvider
    // that wires them together. The AuthenticationManager below then uses it for login.

    /** Exposes the AuthenticationManager so AuthService can call authenticate() on login. */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /** BCrypt is a slow, salted hash — the standard for storing passwords. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Allow the React dev server to call this API from the browser.
     * We use allowedOriginPatterns with "http://localhost:*" so ANY local dev port works
     * (Vite may shift 5173 -> 5174 -> ... if a port is taken). Patterns are required here
     * because allowCredentials(true) forbids a bare "*". In production, replace this with your
     * real frontend domain(s).
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("http://localhost:*", "http://127.0.0.1:*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
