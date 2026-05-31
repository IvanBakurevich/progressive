package com.github.ivanbakurevich.progressive.core.swagger.aggregator.config.properties;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.time.DurationMin;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Getter
@Setter
@Validated
@Component
@Slf4j
@ConfigurationProperties(prefix = "progressive.swagger-aggregator.cache")
public class CacheProperties {

    @NotEmpty
    private String prefix = "openapi:cache:";
    @NotNull(message = "TTL must be not null")
    @DurationMin(minutes = 1, message = "Minimum TTL - 1 minute")
    private Duration ttl;
}
