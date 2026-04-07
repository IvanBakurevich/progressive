package com.github.ivanbakurevich.progressive.gateway.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.*;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String OAUTH_SCHEME_NAME = "spring_oauth";

    @Value("${spring.security.oauth2.client.provider.keycloak.authorization-uri}")
    String authorizationUrl;
    @Value("${spring.security.oauth2.client.provider.keycloak.token-uri}")
    String tokenUrl;

    @Bean
    public OpenApiCustomizer addOauthCustomizer() {
        return openApi -> {
            if (openApi.getComponents() == null) {
                openApi.setComponents(new Components());
            }
            openApi.getComponents().addSecuritySchemes(OAUTH_SCHEME_NAME, createOAuthScheme());
            openApi.addSecurityItem(new SecurityRequirement().addList(OAUTH_SCHEME_NAME));
        };
    }

    @Bean
    public OpenApiCustomizer clearServerCustomizer() {
        // для относительных путей в swagger (/api/v1/...) и вызова gateway, иначе хост из внутреннего сервиса
        return openApi -> openApi.setServers(null);

    }

    private SecurityScheme createOAuthScheme() {
        OAuthFlows flows = createOAuthFlows();
        return new SecurityScheme().type(SecurityScheme.Type.OAUTH2)
                .description("Keycloak OpenID Connect")
                .flows(flows);
    }

    private OAuthFlows createOAuthFlows() {
        return new OAuthFlows()
                .authorizationCode(new OAuthFlow()
                        .authorizationUrl(authorizationUrl)
                        .tokenUrl(tokenUrl)
                        .scopes(new Scopes().addString("openid", "Default scope")));
    }
}
