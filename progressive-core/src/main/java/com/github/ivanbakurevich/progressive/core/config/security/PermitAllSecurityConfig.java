package com.github.ivanbakurevich.progressive.core.config.security;

import com.github.ivanbakurevich.progressive.core.config.diagnostics.DevelopmentFeature;
import com.github.ivanbakurevich.progressive.core.config.diagnostics.SimpleDevelopmentFeature;
import com.github.ivanbakurevich.progressive.core.util.constants.SpringProfile;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Profile(SpringProfile.NO_SECURITY)
@Configuration
@EnableWebSecurity
public class PermitAllSecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .build();
    }

    @Bean
    public DevelopmentFeature permitAllSecurityFeature() {
        return SimpleDevelopmentFeature.of(
                "No-Security Mode",
                "All Security filters and @PreAuthorize checks are bypassed."
        );
    }
}
