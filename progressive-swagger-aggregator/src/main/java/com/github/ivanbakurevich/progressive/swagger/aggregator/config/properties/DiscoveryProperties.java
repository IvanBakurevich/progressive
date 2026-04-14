package com.github.ivanbakurevich.progressive.swagger.aggregator.config.properties;

import jakarta.annotation.PostConstruct;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@Component
@Slf4j
@ConfigurationProperties(prefix = "progressive.swagger-aggregator.discovery")
public class DiscoveryProperties {

    @Positive
    private Long updateDelaySeconds = 3600L;
    private boolean fetchOpenapiOnStartup = true;
    private boolean fetchOpenapiOnRefresh = true;

    @PostConstruct
    public void logConfig() {
        log.info("Discovery properties loaded: updateDelaySeconds={}, fetchOpenapiOnStartup={}, fetchOpenapiOnRefresh={}",
                updateDelaySeconds, fetchOpenapiOnStartup, fetchOpenapiOnRefresh);
    }
}
