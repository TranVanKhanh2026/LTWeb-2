package com.example.shop.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@Order(0) // ⬅⬅⬅ BẮT BUỘC
public class WebSocketSecurityConfig {

    @Bean
    public SecurityFilterChain webSocketFilterChain(HttpSecurity http) throws Exception {

        http
                .securityMatcher("/ws/**", "/topic/**", "/app/**")
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());

        return http.build();
    }
}
