package com.github.ivanbakurevich.progressive.core.swagger.aggregator.config.properties;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@Component
@ConfigurationProperties(prefix = "progressive.swagger-aggregator.source")
public class SourceProperties {
    @NotEmpty(message = "Protocol must not be empty")
    private String protocol = "http";

    @NotEmpty(message = "OpenAPI base path must not be empty")
    private String openApiBasePath = "/api/documentation";
}
