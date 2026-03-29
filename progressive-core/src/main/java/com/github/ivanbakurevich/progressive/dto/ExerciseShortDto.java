package com.github.ivanbakurevich.progressive.dto;

import com.github.ivanbakurevich.progressive.enums.DifficultyLevel;
import com.github.ivanbakurevich.progressive.enums.ExerciseType;
import com.github.ivanbakurevich.progressive.enums.MeasurementType;
import com.github.ivanbakurevich.progressive.enums.MuscleGroup;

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
