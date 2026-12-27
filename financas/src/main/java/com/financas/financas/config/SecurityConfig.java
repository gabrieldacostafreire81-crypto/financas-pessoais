package com.financas.financas.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Única rota pública: criar o primeiro usuário (o Service recusa se já existir um).
                .requestMatchers(HttpMethod.POST, "/api/usuarios").permitAll()
                // Todo o resto exige login.
                .anyRequest().authenticated())
            // Login por formulário, com sessão em cookie. CSRF continua ligado (padrão).
            .formLogin(Customizer.withDefaults())
            // Rota pública e sem sessão: CSRF não protege nada nela, então só ela fica de fora.
            .csrf(csrf -> csrf.ignoringRequestMatchers("/api/usuarios"));
        return http.build();
    }
}
