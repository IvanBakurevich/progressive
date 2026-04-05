package com.github.ivanbakurevich.progressive.gateway.config.properties;


import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "gateway.documentation")
public class OpenApiServicesProperties {
    private Duration cacheTtl = Duration.ofMinutes(10);
    private Map<String, ServiceInfo> services = new HashMap<>();

    @Getter
    @Setter
    public static class ServiceInfo {
        private String url;
    }
}
