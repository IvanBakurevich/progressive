package com.github.ivanbakurevich.progressive.core.integration.e2e.config.diagnostics;

import com.github.ivanbakurevich.progressive.core.annotation.E2E;
import com.github.ivanbakurevich.progressive.core.config.diagnostics.DevelopmentFeaturesDiagnosticsListener;
import com.github.ivanbakurevich.progressive.core.config.security.PermitAllSecurityConfig;
import com.github.ivanbakurevich.progressive.core.integration.e2e.BaseE2ETest;
import com.github.ivanbakurevich.progressive.core.util.constants.SpringProfile;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@E2E
@ActiveProfiles(profiles = SpringProfile.NO_SECURITY)
@TestPropertySource(properties = "progressive.diagnostics.fail-on-dev-features=false")
@DisplayName("E2E: Development Features - Success Startup Mode")
class DevelopmentFeaturesSuccessE2ETest extends BaseE2ETest {

    @Autowired
    private ApplicationContext context;

    @Test
    @DisplayName("Should start application successfully when failOnDevFeatures is false")
    void shouldStartApplicationSuccessfully() {
        assertThat(context).isNotNull();
        assertThat(context.getBeansOfType(PermitAllSecurityConfig.class)).hasSize(1);
        assertThat(context.getBeansOfType(DevelopmentFeaturesDiagnosticsListener.class)).hasSize(1);
    }
}
