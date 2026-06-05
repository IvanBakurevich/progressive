package com.github.ivanbakurevich.progressive.core.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = DiagnosticsProperties.PREFIX)
public class DiagnosticsProperties {

    public static final String PREFIX = "progressive.diagnostics";

    /**
     * Разрешить вывод списка активных development-фич в лог при старте.
     */
    private Boolean logDevFeatures = true;

    /**
     * Блокировать запуск приложения, если обнаружены активные development-фичи
     */
    private Boolean failOnDevFeatures = false;

}
