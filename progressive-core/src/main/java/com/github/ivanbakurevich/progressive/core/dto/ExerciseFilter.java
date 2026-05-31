package com.github.ivanbakurevich.progressive.core.dto;

import com.github.ivanbakurevich.progressive.core.enums.DifficultyLevel;
import com.github.ivanbakurevich.progressive.core.enums.ExerciseType;
import com.github.ivanbakurevich.progressive.core.enums.MuscleGroup;

import java.util.Set;

public record ExerciseFilter(
        ExerciseType type,
        DifficultyLevel difficulty,
        String name,
        Set<MuscleGroup> muscleGroups
) {
}
