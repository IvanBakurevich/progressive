package com.github.ivanbakurevich.progressive.core.unit.config.diagnostics;

import com.github.ivanbakurevich.progressive.core.annotation.Unit;
import com.github.ivanbakurevich.progressive.core.config.diagnostics.SimpleDevelopmentFeature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Unit
@DisplayName("Unit: SimpleDevelopmentFeature Validation Tests")
class SimpleDevelopmentFeatureTest {

    @Test
    @DisplayName("Should successfully create feature when arguments are valid")
    void shouldCreateFeatureWhenArgsAreValid() {
        String expectedName = "Test Feature";
        String expectedDescription = "Test Description";

        SimpleDevelopmentFeature feature = new SimpleDevelopmentFeature(expectedName, expectedDescription);

        assertThat(feature.getName()).isEqualTo(expectedName);
        assertThat(feature.getDescription()).isEqualTo(expectedDescription);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    @DisplayName("Should throw exception when name is blank, empty or null")
    void shouldThrowExceptionWhenNameIsBlank(String invalidName) {
        assertThatThrownBy(() -> new SimpleDevelopmentFeature(invalidName, "Valid Description"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("name cannot be blank");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    @DisplayName("Should throw exception when description is blank, empty or null")
    void shouldThrowExceptionWhenDescriptionIsBlank(String invalidDescription) {
        assertThatThrownBy(() -> new SimpleDevelopmentFeature("Valid Name", invalidDescription))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("description cannot be blank");
    }
}
