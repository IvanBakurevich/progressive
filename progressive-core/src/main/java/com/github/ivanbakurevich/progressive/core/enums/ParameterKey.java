package com.github.ivanbakurevich.progressive.core.enums;

import com.github.ivanbakurevich.progressive.core.exception.BusinessValidationException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@RequiredArgsConstructor
@Getter
public enum ParameterKey {
    WEIGHT("weight", "кг", 0.5),
    DISTANCE("distance", "м", null),
    REPS("reps", "раз", null),
    DURATION("duration", "сек", null);

    private final String key;
    private final String unit;
    private final Double fractionalStep;

    //TODO unit test
    public void validateValue(Object value) {
        if (value == null) return;

        if (!(value instanceof Number num)) {
            throw new BusinessValidationException(String.format("%s (%s) должен быть числом", key, value));
        }

        double val = num.doubleValue();

        if (val < 0) {
            throw new BusinessValidationException(String.format("%s (%s) не может быть отрицательным", key, val));
        }

        if (fractionalStep == null) {
            if (!isValidInteger(val)) {
                throw new BusinessValidationException(String.format("%s (%s) должен быть целым числом", key, val));
            }
        } else if (!isValidByFractionalStep(val)) {
            throw new BusinessValidationException(
                    String.format("%s (%s) должен быть кратен шагу %s", key, val, fractionalStep)
            );

        }
    }

    private boolean isValidInteger(double value) {
        return value % 1 == 0;
    }

    private boolean isValidByFractionalStep(double value) {
        if (fractionalStep == null) {
            return true;
        }
        BigDecimal bValue = BigDecimal.valueOf(value);
        BigDecimal bStep = BigDecimal.valueOf(fractionalStep);
        return bValue.remainder(bStep).compareTo(BigDecimal.ZERO) == 0;
    }
}