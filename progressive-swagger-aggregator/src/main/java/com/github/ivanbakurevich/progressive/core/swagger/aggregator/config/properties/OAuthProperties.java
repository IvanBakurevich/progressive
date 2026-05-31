package com.github.ivanbakurevich.progressive.core.swagger.aggregator.config.properties;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@Validated
@Component
@ConfigurationProperties(prefix = "progressive.swagger-aggregator.oauth")
public class OAuthProperties {
    @NotEmpty(message = "Authorization URL must not be empty")
    private String authorizationUrl;

    @NotEmpty(message = "Token URL must not be empty")
    private String tokenUrl;

    @NotEmpty(message = "At least one scope must be defined")
    private Map<String, String> scopes = new HashMap<>();
}
