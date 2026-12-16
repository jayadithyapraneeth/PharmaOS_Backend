package com.springboot.pharmaos.pharmaos_backend.config;

import com.springboot.pharmaos.pharmaos_backend.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {


    private final JwtAuthenticationFilter jwtAuthenticationFilter;//a filter class for every incoming request and outgoing response

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // 1. Public Whitelist: Registration, Login & Refresh Token endpoints
                        .requestMatchers(
                                "/api/pharmaos1/auth/register",
                                "/api/pharmaos1/auth/login",
                                "/api/pharmaos1/auth/refresh",
                                "/error",
                                "/", "/*.html", "/*.js", "/*.css", "/images/**"//these are allowed for optional or formality purpose only
                        ).permitAll()

                        // 2. Administrator-only routes
                        .requestMatchers("/api/pharmaos1/admin/**").hasRole("ADMINISTRATOR")

                        // 3. User Self-Service / Verification Tracking (Allowed for PENDING_VERIFICATION & ACTIVE)
                        .requestMatchers(
                                "/api/pharmaos1/users/profile/**",
                                "/api/pharmaos1/users/trackDocumentVerification/**",
                                "/api/pharmaos1/users/*submitdocuments"
                        ).authenticated()

                        // 4. Trading & Inventory Features (Restricted strictly to ACTIVE accounts)
                        .requestMatchers("/api/pharmaos1/orders/**").hasAnyRole("STOCKIST", "BRAND", "MANUFACTURER")
                        .requestMatchers("/api/pharmaos1/products/**").hasAnyRole("STOCKIST", "BRAND", "MANUFACTURER")

                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}