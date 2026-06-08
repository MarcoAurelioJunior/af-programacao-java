package com.chamados.af.security;

import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .headers(h -> h.frameOptions(f -> f.sameOrigin())) // H2 console
                .authorizeHttpRequests(auth -> auth
                // públicas
                .requestMatchers("/auth/**", "/api/public/**", "/h2-console/**").permitAll()
                // usuários: somente ADMIN
                .requestMatchers("/usuarios/**").hasRole("ADMIN")
                // categorias: GET autenticado, alterações só ADMIN
                .requestMatchers(HttpMethod.GET, "/categorias/**").authenticated()
                .requestMatchers("/categorias/**").hasRole("ADMIN")
                // chamados
                .requestMatchers(HttpMethod.POST, "/chamados").hasAnyRole("CLIENTE", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/chamados/meus").hasAnyRole("CLIENTE", "TECNICO", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/chamados/**").hasAnyRole("TECNICO", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/chamados/**").hasAnyRole("TECNICO", "ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/chamados/**").hasAnyRole("TECNICO", "ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/chamados/**").hasRole("ADMIN")
                // respostas dos chamados
                .requestMatchers(HttpMethod.POST, "/chamados/*/respostas").hasAnyRole("TECNICO", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/chamados/*/respostas").authenticated()
                .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
