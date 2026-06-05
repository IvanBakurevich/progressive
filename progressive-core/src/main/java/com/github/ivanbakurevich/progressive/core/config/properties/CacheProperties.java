package com.github.ivanbakurevich.progressive.core.config.properties;


import com.github.ivanbakurevich.progressive.core.config.cache.validation.ValidCacheNames;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Configuration properties for the application caching infrastructure built on top of Redis.
 * <p>
 * This class maps properties from the external configuration files (e.g., {@code application.yml})
 * under the {@value #CONFIG_PREFIX} prefix. It enforces strict validation during application startup
 * to prevent misconfigurations and typing errors.
 *
 * @author ivanbakurevich
 */
@Getter
@Setter
@Validated
@Component
@ConfigurationProperties(prefix = CacheProperties.CONFIG_PREFIX)
public class CacheProperties {

    public static final String CONFIG_PREFIX = "progressive.cache";

    /**
     * The global prefix appended to all keys generated in the Redis storage.
     * Used for namespace separation within shared Redis databases (e.g., multi-service environments).
     * Must not be blank.
     */
    @NotBlank
    private String prefix = "progressive-core:";

    /**
     * The fallback Time-To-Live (TTL) duration applied to any cache that does not have
     * an explicitly defined individual TTL in the {@link #ttls} map.
     * Must not be null.
     * <p>
     * Default value is 10 minutes.
     */
    @NotNull
    private Duration defaultTtl = Duration.ofMinutes(10);

    /**
     * A map configuring custom Time-To-Live (TTL) durations for specific cache spaces.
     * <ul>
     *   <li><b>Key:</b> The unique name of the target cache.</li>
     *   <li><b>Value:</b> The non-null {@link Duration} specifying the lifespan of cache entries.</li>
     * </ul>
     * <p>
     * This map is strictly validated against pre-declared Java constants to prevent typos.
     * This validation can be bypassed by setting {@link #disableTtlsNameValidation} to {@code true}.
     * Initialized as an empty {@link HashMap} by default to prevent {@link NullPointerException}.
     */
    @ValidCacheNames
    private Map<String, @NotNull Duration> ttls = new HashMap<>();

    /**
     * Emergency toggle switch to control the strict name validation of the {@link #ttls} keys.
     * <ul>
     *   <li>{@code false} (Default): Strict validation is active. The application will fail to start
     *   if an unrecognized cache name is detected in the configuration file (Fail-Fast behavior).</li>
     *   <li>{@code true}: Validation is bypassed. Typing errors in cache names will be ignored, and
     *   misconfigured caches will silently fall back to using the {@link #defaultTtl}.</li>
     * </ul>
     */
    private boolean disableTtlsNameValidation = false;

}
