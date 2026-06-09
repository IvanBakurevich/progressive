package com.github.ivanbakurevich.progressive.core.integration.e2e.config.diagnostics;

import com.github.ivanbakurevich.progressive.core.ProgressiveCoreApplication;
import com.github.ivanbakurevich.progressive.core.annotation.E2E;
import com.github.ivanbakurevich.progressive.core.integration.e2e.BaseE2ETest;
import com.github.ivanbakurevich.progressive.core.util.AppArgs;
import com.github.ivanbakurevich.progressive.core.util.constants.SpringProfile;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@E2E
@DisplayName("E2E: Development Features - Failure Startup Mode")
class DevelopmentFeaturesFailureE2ETest extends BaseE2ETest {

    @Test
    @DisplayName("Should CRASH application on startup when NO_SECURITY is active and failOnDevFeatures is true")
    void shouldCrashApplicationOnStartup() {
        String[] args = AppArgs.of(defaultContainersEnv())
                .append("spring.profiles.include", SpringProfile.NO_SECURITY)
                .append("progressive.diagnostics.fail-on-dev-features", "true")
                .toArgs();
        assertThatThrownBy(() -> SpringApplication.run(ProgressiveCoreApplication.class, args))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("CRITICAL SECURITY BLOCK");

    }
}
