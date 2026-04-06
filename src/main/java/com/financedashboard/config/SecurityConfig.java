package com.financedashboard.config;

import com.financedashboard.security.JwtAuthenticationFilter;
import com.financedashboard.security.JwtProperties;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@EnableConfigurationProperties({JwtProperties.class, RateLimitProperties.class})
@RequiredArgsConstructor
public class SecurityConfig {

    private final Optional<JwtAuthenticationFilter> jwtAuthenticationFilter;
    private final JwtProperties jwtProperties;
    private final RateLimitFilter rateLimitFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration)
            throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable);
        http.sessionManagement(
                session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        http.headers(
                headers ->
                        headers.frameOptions(
                                frame -> frame.sameOrigin())); // allow H2 console in frame when using local profile

        http.authorizeHttpRequests(
                auth ->
                        auth.requestMatchers(
                                        "/api/v1/auth/login",
                                        "/v3/api-docs",
                                        "/v3/api-docs/**",
                                        "/swagger-ui/**",
                                        "/swagger-ui.html",
                                        "/swagger-ui/index.html",
                                        "/h2-console",
                                        "/h2-console/**")
                                .permitAll()
                                .anyRequest()
                                .authenticated());

        http.addFilterBefore(rateLimitFilter, UsernamePasswordAuthenticationFilter.class);

        if (jwtProperties.isEnabled()) {
            jwtAuthenticationFilter.ifPresent(
                    f -> http.addFilterBefore(f, UsernamePasswordAuthenticationFilter.class));
            http.httpBasic(AbstractHttpConfigurer::disable);
        } else {
            http.httpBasic(Customizer.withDefaults());
        }

        return http.build();
    }
}
