package com.github.ivanbakurevich.progressive.core.integration.e2e.config.diagnostics;

import com.github.ivanbakurevich.progressive.core.ProgressiveCoreApplication;
import com.github.ivanbakurevich.progressive.core.annotation.E2E;
import com.github.ivanbakurevich.progressive.core.integration.e2e.BaseE2ETest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.jdbc.autoconfigure.JdbcConnectionDetails;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@E2E
@DisplayName("E2E: Development Features - Failure Startup Mode")
class DevelopmentFeaturesFailureE2ETest extends BaseE2ETest {

    @Autowired
    private JdbcConnectionDetails connectionDetails;

    @Test
    @DisplayName("Should CRASH application on startup when NO_SECURITY is active and failOnDevFeatures is true")
    void shouldCrashApplicationOnStartup() {
        String[] args = new String[]{
                "--POSTGRES_URL=" + connectionDetails.getJdbcUrl(),
                "--POSTGRES_USERNAME=" + connectionDetails.getUsername(),
                "--POSTGRES_PASSWORD=" + connectionDetails.getPassword(),
                "--spring.profiles.include=integration-e2e-test,no-security",
                "--progressive.diagnostics.fail-on-dev-features=true"
        };

        assertThatThrownBy(() -> SpringApplication.run(ProgressiveCoreApplication.class, args))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("CRITICAL SECURITY BLOCK");

    }
}
