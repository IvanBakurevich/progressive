package com.github.ivanbakurevich.progressive.core.swagger.aggregator.config.properties;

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
@ConfigurationProperties(prefix = "progressive.swagger-aggregator.coordination")
public class SynchronizationProperties {

    @Positive
    private Long syncIntervalSeconds = 3600L;
    //todo fetch policy: onstart onrefresh
    private boolean fetchOpenapiOnStartup = true;
    private boolean fetchOpenapiOnRefresh = true;

    @PostConstruct
    public void logConfig() {
        log.info("Coordination properties loaded: syncIntervalSeconds={}, fetchOpenapiOnStartup={}, fetchOpenapiOnRefresh={}",
                syncIntervalSeconds, fetchOpenapiOnStartup, fetchOpenapiOnRefresh);
    }
}
