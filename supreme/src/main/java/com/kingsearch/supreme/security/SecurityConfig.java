
package com.kingsearch.supreme.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> auth

                        // Public pages and static files
                        .requestMatchers(
                                new AntPathRequestMatcher("/"),
                                new AntPathRequestMatcher("/index.html"),
                                new AntPathRequestMatcher("/pages/**"),
                                new AntPathRequestMatcher("/css/**"),
                                new AntPathRequestMatcher("/js/**"),
                                new AntPathRequestMatcher("/images/**"),
                                new AntPathRequestMatcher("/uploads/**"),
                                new AntPathRequestMatcher("/users/register", "POST"),
                                new AntPathRequestMatcher("/users/login", "POST"),
                                new AntPathRequestMatcher("/upload/**"),
                                new AntPathRequestMatcher("/h2-console/**")
                        ).permitAll()



                        // Public item searching (specific GET routes)
                        .requestMatchers(
                                new AntPathRequestMatcher("/items/search/**"),
                                new AntPathRequestMatcher("/items/search", "GET")
                        ).permitAll()

                        // Allow device-authenticated GPS updates
                        .requestMatchers(
                                new AntPathRequestMatcher(
                                        "/api/device-tracking/*/location", "POST")
                        ).permitAll()

                        // Require authentication for other requests
                        .anyRequest().authenticated()
                )

                .headers(headers ->
                        headers.frameOptions(frame -> frame.disable()));

        return http.build();
    }
}
