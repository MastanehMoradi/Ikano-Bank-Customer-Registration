package com.ikano.ikanotest.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {


    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        //In real code production the APIS must be authenticated and authorized with correct roles
        // so we need to define which urls are allowed and which ones need authentication
        return http
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/h2-console/**"))
                .headers(headers ->
                        headers.frameOptions(frame ->
                                frame.sameOrigin()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/h2-console/**")
                        .permitAll()
                        .requestMatchers("/v3/api-docs/**",  "/swagger-resources/**",
                                "/swagger-ui/**", "/webjars/**").permitAll()
                        .anyRequest()
                        .permitAll())//It is just for the sample project, for real production it will need more permission
                .build();
    }
}
