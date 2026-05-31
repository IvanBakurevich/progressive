package com.github.ivanbakurevich.progressive.core.unit.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.apache.commons.lang3.StringUtils;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

abstract class BaseValidationTest {

    protected static final Validator validator;

    static {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        }
    }

    protected <T> Set<ConstraintViolation<T>> validate(T dto) {
        return validator.validate(dto);
    }

    protected <T> void assertHasError(Set<ConstraintViolation<T>> violations, String fieldName) {
        assertHasError(violations, fieldName, null);
    }

    protected <T> void assertHasError(Set<ConstraintViolation<T>> violations, String fieldName, String expectedMessagePart) {
        boolean hasError = violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals(fieldName)
                        && (expectedMessagePart == null || v.getMessage().contains(expectedMessagePart)));

        var msg = expectedMessagePart != null ? " with message part: " + expectedMessagePart : StringUtils.EMPTY;
        assertThat(hasError)
                .as("Expected violation on field '%s'%s. Actual violations: %s",
                        fieldName, msg, violations)
                .isTrue();
    }
}
