package com.github.ivanbakurevich.progressive.core.swagger.aggregator.customizer;

import com.github.ivanbakurevich.progressive.core.swagger.aggregator.config.properties.OAuthProperties;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.*;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OAuthOpenApiCustomizer implements OpenApiCustomizer {

    private static final String OAUTH_SCHEME_NAME = "spring_oauth";
    private final OAuthProperties oauthProperties;

    @Override
    public void customise(OpenAPI openApi) {
        if (openApi.getComponents() == null) {
            openApi.setComponents(new Components());
        }
        openApi.getComponents().addSecuritySchemes(OAUTH_SCHEME_NAME, createOAuthScheme());
        openApi.addSecurityItem(new SecurityRequirement().addList(OAUTH_SCHEME_NAME));
    }

    private SecurityScheme createOAuthScheme() {
        OAuthFlows flows = createOAuthFlows();
        return new SecurityScheme().type(SecurityScheme.Type.OAUTH2)
                .description("Keycloak OpenID Connect")
                .flows(flows);
    }

    private OAuthFlows createOAuthFlows() {
        Scopes oauthScopes = new Scopes();
        if (oauthProperties.getScopes() != null) {
            oauthProperties.getScopes().forEach(oauthScopes::addString);
        }

        return new OAuthFlows()
                .authorizationCode(new OAuthFlow()
                        .authorizationUrl(oauthProperties.getAuthorizationUrl())
                        .tokenUrl(oauthProperties.getTokenUrl())
                        .scopes(oauthScopes));
    }
}
