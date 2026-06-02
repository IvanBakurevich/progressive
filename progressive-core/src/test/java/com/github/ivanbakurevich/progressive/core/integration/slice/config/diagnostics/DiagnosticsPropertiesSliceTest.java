package com.github.ivanbakurevich.progressive.core.integration.slice.config.diagnostics;

import com.github.ivanbakurevich.progressive.core.annotation.Slice;
import com.github.ivanbakurevich.progressive.core.config.properties.DiagnosticsProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.assertj.core.api.Assertions.assertThat;

@Slice
@ExtendWith(SpringExtension.class)
@EnableConfigurationProperties(DiagnosticsProperties.class)
@TestPropertySource(properties = {
        "progressive.diagnostics.log-dev-features=false",
        "progressive.diagnostics.fail-on-dev-features=true"
})
@DisplayName("Slice: DiagnosticsProperties Data Binding Tests")
class DiagnosticsPropertiesSliceTest {

    @Autowired
    private DiagnosticsProperties properties;

    @Test
    @DisplayName("Should correctly bind properties from isolated test property source")
    void shouldBindPropertiesFromTestPropertySource() {
        assertThat(properties).isNotNull();

        assertThat(properties.getLogDevFeatures()).isFalse();
        assertThat(properties.getFailOnDevFeatures()).isTrue();
    }
}
