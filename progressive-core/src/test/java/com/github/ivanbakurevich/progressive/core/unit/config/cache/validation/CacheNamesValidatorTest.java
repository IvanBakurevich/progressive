package com.github.ivanbakurevich.progressive.core.unit.config.cache.validation;

import com.github.ivanbakurevich.progressive.core.annotation.Unit;
import com.github.ivanbakurevich.progressive.core.config.cache.validation.CacheNamesValidator;
import com.github.ivanbakurevich.progressive.core.config.properties.CacheValidationProperties;
import com.github.ivanbakurevich.progressive.core.util.constants.CacheNames;
import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.util.Collections;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@Unit
@ExtendWith(MockitoExtension.class)
@DisplayName("Unit tests for CacheNamesValidator")
class CacheNamesValidatorTest {

    @Mock
    private ConstraintValidatorContext validatorContext;

    private CacheValidationProperties validationProperties;
    private CacheNamesValidator validator;

    private Map<String, Duration> validCacheNames;
    private Map<String, Duration> invalidCacheNames;

    @BeforeEach
    void setUp() {
        this.validationProperties = new CacheValidationProperties();
        this.validator = new CacheNamesValidator(validationProperties);
        this.validCacheNames = Map.of(
                CacheNames.EQUIPMENTS, Duration.ofMinutes(5)
        );
        this.invalidCacheNames = Map.of(
                CacheNames.EQUIPMENTS, Duration.ofMinutes(5),
                "non-existent-name", Duration.ofMinutes(5)
        );
    }

    @Test
    @DisplayName("Should pass validation when all cache names are valid constants")
    void shouldPassValidation_WhenAllCacheNamesAreValid() {
        boolean result = validator.isValid(validCacheNames, validatorContext);
        assertThat(result).isTrue();
        verifyNoInteractions(validatorContext);
    }

    @Test
    @DisplayName("Should pass validation when ttls map is null or empty")
    void shouldPassValidation_WhenTtlsMapIsNullOrEmpty() {
        assertThat(validator.isValid(null, validatorContext)).isTrue();
        assertThat(validator.isValid(Collections.emptyMap(), validatorContext)).isTrue();
        verifyNoInteractions(validatorContext);
    }

    @Test
    @DisplayName("Should bypass validation and return true when emergency toggle is enabled")
    void shouldBypassValidation_WhenToggleIsEnabled() {
        validationProperties.setDisableTtlsName(true);
        boolean result = validator.isValid(invalidCacheNames, validatorContext);
        assertThat(result).isTrue();
        verifyNoInteractions(validatorContext);
    }

    @Test
    @DisplayName("Should fail validation and accumulate all unknown cache names into custom error message")
    void shouldFailValidation_AndAccumulateErrors_WhenUnknownCacheNamesDetected() {
        ConstraintValidatorContext.ConstraintViolationBuilder violationBuilder = mock(ConstraintValidatorContext.ConstraintViolationBuilder.class);
        doNothing().when(validatorContext).disableDefaultConstraintViolation();
        when(validatorContext.buildConstraintViolationWithTemplate(anyString())).thenReturn(violationBuilder);
        when(violationBuilder.addConstraintViolation()).thenReturn(validatorContext);

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);

        boolean result = validator.isValid(invalidCacheNames, validatorContext);

        assertThat(result).isFalse(); // Корректно упали

        verify(validatorContext).disableDefaultConstraintViolation();
        verify(validatorContext).buildConstraintViolationWithTemplate(messageCaptor.capture());
        verify(violationBuilder).addConstraintViolation();

        String errorMessage = messageCaptor.getValue();
        assertThat(errorMessage)
                .containsSubsequence(
                        "Unknown cache names",
                        "[non-existent-name]",
                        "Allowed values",
                        "[equipments]"
                );
    }
}
