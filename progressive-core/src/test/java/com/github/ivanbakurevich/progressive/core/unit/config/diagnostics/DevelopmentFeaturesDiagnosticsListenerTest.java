package com.github.ivanbakurevich.progressive.core.unit.config.diagnostics;

import com.github.ivanbakurevich.progressive.core.annotation.Unit;
import com.github.ivanbakurevich.progressive.core.config.diagnostics.DevelopmentFeature;
import com.github.ivanbakurevich.progressive.core.config.diagnostics.DevelopmentFeaturesDiagnosticsListener;
import com.github.ivanbakurevich.progressive.core.config.diagnostics.SimpleDevelopmentFeature;
import com.github.ivanbakurevich.progressive.core.config.properties.DiagnosticsProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.event.Level;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Unit
@ExtendWith(OutputCaptureExtension.class)
@DisplayName("Unit: DevelopmentFeaturesDiagnosticsListener Tests")
class DevelopmentFeaturesDiagnosticsListenerTest {

    private static final String LOG_LEVEL = Level.WARN.name();
    private static final String FEATURE_NAME = "No-Security Mode";
    private static final String FEATURE_DESC = "Bypassed security checks";

    private DiagnosticsProperties properties;
    private List<DevelopmentFeature> developmentFeatures;
    private String expectedFeatureLine;

    @BeforeEach
    void setUp() {
        properties = new DiagnosticsProperties();
        developmentFeatures = List.of(SimpleDevelopmentFeature.of(FEATURE_NAME, FEATURE_DESC));
        expectedFeatureLine = String.format(
                DevelopmentFeaturesDiagnosticsListener.FEATURE_LINE_TEMPLATE,
                FEATURE_NAME,
                FEATURE_DESC
        );
    }

    @Test
    @DisplayName("Scenario A: Should do nothing when features list is empty")
    void shouldDoNothingWhenFeaturesListIsEmpty(CapturedOutput output) {
        List<DevelopmentFeature> emptyFeatures = Collections.emptyList();
        properties.setFailOnDevFeatures(true);
        properties.setLogDevFeatures(true);

        DevelopmentFeaturesDiagnosticsListener listener =
                new DevelopmentFeaturesDiagnosticsListener(emptyFeatures, properties);

        listener.logActiveFeatures();

        assertThat(output.getOut()).isEmpty();
    }

    @Test
    @DisplayName("Scenario B: Should throw IllegalStateException when failOnDevFeatures is true")
    void shouldThrowIllegalStateExceptionWhenFailOnDevFeaturesIsTrue() {
        properties.setFailOnDevFeatures(true);

        DevelopmentFeaturesDiagnosticsListener listener =
                new DevelopmentFeaturesDiagnosticsListener(developmentFeatures, properties);

        String expectedErrorMessage = DevelopmentFeaturesDiagnosticsListener.ERROR_TEMPLATE
                .formatted(expectedFeatureLine);

        assertThatThrownBy(listener::logActiveFeatures)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage(expectedErrorMessage);
    }

    @Test
    @DisplayName("Scenario C: Should log WARN when logDevFeatures is true and failOnDevFeatures is false")
    void shouldLogWarnWhenLogDevFeaturesIsTrueAndFailIsFalse(CapturedOutput output) {
        properties.setFailOnDevFeatures(false);
        properties.setLogDevFeatures(true);

        DevelopmentFeaturesDiagnosticsListener listener =
                new DevelopmentFeaturesDiagnosticsListener(developmentFeatures, properties);

        listener.logActiveFeatures();

        assertThat(output.getOut())
                .contains(LOG_LEVEL)
                .contains(DevelopmentFeaturesDiagnosticsListener.LOG_MESSAGE_TEMPLATE.replace("{}", ""))
                .contains(expectedFeatureLine);
    }

    @Test
    @DisplayName("Scenario D: Should be silent when all properties are false")
    void shouldBeSilentWhenAllPropertiesAreFalse(CapturedOutput output) {
        properties.setFailOnDevFeatures(false);
        properties.setLogDevFeatures(false);

        DevelopmentFeaturesDiagnosticsListener listener =
                new DevelopmentFeaturesDiagnosticsListener(developmentFeatures, properties);

        listener.logActiveFeatures();

        assertThat(output.getOut()).isEmpty();
    }
}
