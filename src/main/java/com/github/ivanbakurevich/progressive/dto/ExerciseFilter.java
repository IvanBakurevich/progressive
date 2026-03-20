package com.github.ivanbakurevich.progressive.dto;

import com.github.ivanbakurevich.progressive.enums.DifficultyLevel;
import com.github.ivanbakurevich.progressive.enums.ExerciseType;
import com.github.ivanbakurevich.progressive.enums.MuscleGroup;

import java.util.Set;

public record ExerciseFilter(
        ExerciseType type,
        DifficultyLevel difficulty,
        String name,
        Set<MuscleGroup> muscleGroups
) {
}
