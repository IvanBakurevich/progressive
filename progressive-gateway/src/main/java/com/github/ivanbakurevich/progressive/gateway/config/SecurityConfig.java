package com.github.ivanbakurevich.progressive.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers("/actuator/**").permitAll()
                        .pathMatchers("/docs", "/swagger-ui/**", "/api/documentation/**").permitAll()
                        // вызов через proxy для добавления oauth2 в openApi внутренних сервисов
                        .pathMatchers("/proxy/docs/**").permitAll()
                        .anyExchange().authenticated()
                )
                .oauth2Login(org.springframework.security.config.Customizer.withDefaults())
                .build();
    }
}
