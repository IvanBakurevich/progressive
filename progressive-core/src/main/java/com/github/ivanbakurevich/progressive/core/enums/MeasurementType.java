package com.github.ivanbakurevich.progressive.core.enums;

import com.github.ivanbakurevich.progressive.core.exception.BusinessValidationException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Map;
import java.util.Set;

@RequiredArgsConstructor
@Getter
public enum MeasurementType {
    REPS_WEIGHT("Вес и повторения", Set.of(ParameterKey.REPS, ParameterKey.WEIGHT)),
    REPS("Только повторения", Set.of(ParameterKey.REPS)),
    DURATION("Только время", Set.of(ParameterKey.DURATION)),
    DISTANCE("Дистанция", Set.of(ParameterKey.DISTANCE));

    private final String description;
    private final Set<ParameterKey> allowedKeys;

    //TODO unit test
    public void validateKeysAndValues(Map<ParameterKey, Object> params) {
        if (params == null || params.isEmpty()) return;

        params.forEach((key, val) -> {
            if (!allowedKeys.contains(key)) {
                throw new BusinessValidationException(String.format(
                        "Default parameter '%s' not allowed for exercise with measurement type '%s'" , key, this.name()));
            }
            key.validateValue(val);
        });
    }
}
