package com.egemen.emailtaskconverter.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Same pattern as the Azure delegated-flow project: any unauthenticated
 * request gets redirected to the identity provider's real login page —
 * here, Google's — and Spring Security handles the whole exchange for us.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .anyRequest().authenticated()
            )
            .oauth2Login(oauth2 -> {});
        return http.build();
    }
}
