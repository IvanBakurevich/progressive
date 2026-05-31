package com.github.ivanbakurevich.progressive.core.dto;

import com.github.ivanbakurevich.progressive.core.enums.DifficultyLevel;
import com.github.ivanbakurevich.progressive.core.enums.ExerciseType;
import com.github.ivanbakurevich.progressive.core.enums.MeasurementType;
import com.github.ivanbakurevich.progressive.core.enums.MuscleGroup;

import java.util.Set;

public record ExerciseShortDto(
        Long id,
        String name,
        ExerciseType type,
        DifficultyLevel difficulty,
        Set<MuscleGroup> muscleGroups,
        MeasurementType measurementType
) {
}
