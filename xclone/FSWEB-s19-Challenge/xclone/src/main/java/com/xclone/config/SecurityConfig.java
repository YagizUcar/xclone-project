package com.xclone.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> {}) // <-- BU SATIR ŞART! Spring Security'nin CORS kurallarını tanımasını sağlar.
                .csrf(csrf -> csrf.disable()) // API testleri için CSRF korumasını devre dışı bırakıyoruz
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll() // Tüm endpointleri dışarıya açıyoruz
                );
        return http.build();
    }
}