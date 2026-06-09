package com.github.ivanbakurevich.progressive.core.integration.e2e.config.cache;

import com.github.ivanbakurevich.progressive.core.ProgressiveCoreApplication;
import com.github.ivanbakurevich.progressive.core.annotation.E2E;
import com.github.ivanbakurevich.progressive.core.integration.e2e.BaseE2ETest;
import com.github.ivanbakurevich.progressive.core.util.AppArgs;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesBindException;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@E2E
@DisplayName("E2E: Cache Configuration Validation")
class CacheValidationFailureE2ETest extends BaseE2ETest {

    @Test
    @DisplayName("Should CRASH application on startup when invalid cache names are provided")
    void shouldCrashOnInvalidCacheNames() {
        String[] args = AppArgs.of(defaultContainersEnv())
                .append("progressive.cache.ttls[invalid-cache-name]", "1h")
                .toArgs();

        assertThatThrownBy(() -> SpringApplication.run(ProgressiveCoreApplication.class, args))
                .isInstanceOf(ConfigurationPropertiesBindException.class)
                .hasStackTraceContaining("Unknown cache names found in properties: [invalid-cache-name]");
    }

}
