package com.utp.yachaytinkiy.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.http.SessionCreationPolicy;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. Deshabilitar CSRF: Esencial para APIs RESTful que no usan sesiones/cookies.
                .csrf(csrf -> csrf.disable())
                // 2. Definir las reglas de autorización para cada ruta
                .authorizeHttpRequests(auth -> auth
                // 3. Permitir el acceso PÚBLICO a los endpoints de registro y autenticación
                .requestMatchers("/api/registro/**", "/api/auth/**").permitAll()
                // 4. Exigir autenticación para CUALQUIER OTRA petición
                .anyRequest().authenticated()
                )
                // 5. Configurar la gestión de sesiones como STATELESS (sin estado)
                // Esto es estándar para APIs que usarán tokens como JWT.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        return http.build();
    }


    
}
