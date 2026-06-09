package com.github.ivanbakurevich.progressive.core.config.properties;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@FieldNameConstants
@Validated
@Component
@ConfigurationProperties(prefix = CacheValidationProperties.CONFIG_PREFIX)
public class CacheValidationProperties {

    public static final String CONFIG_PREFIX = "progressive.cache.validation";

    /**
     * Emergency toggle switch to control the strict name validation of the {@link CacheProperties#getTtls()} keys.
     * <ul>
     *   <li>{@code false} (Default): Strict validation is active. The application will fail to start
     *   if an unrecognized cache name is detected in the configuration file (Fail-Fast behavior).</li>
     *   <li>{@code true}: Validation is bypassed. Typing errors in cache names will be ignored, and
     *   misconfigured caches will silently fall back to using the {@link CacheProperties#getDefaultTtl()}.</li>
     * </ul>
     */
    private Boolean disableTtlsName = false;
}
