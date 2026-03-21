package com.github.ivanbakurevich.progressive.dto;

import com.github.ivanbakurevich.progressive.enums.DifficultyLevel;
import com.github.ivanbakurevich.progressive.enums.ExerciseType;
import com.github.ivanbakurevich.progressive.enums.MuscleGroup;
import com.github.ivanbakurevich.progressive.enums.TrainingPhase;

import java.util.List;
import java.util.Set;

public record ExerciseFullDto(
        Long id,
        String name,
        ExerciseType type,
        DifficultyLevel difficulty,
        Set<MuscleGroup> muscleGroups,
        Set<TrainingPhase> trainingPhases,
        List<EquipmentDto> equipment,
        ExerciseDetailsDto details
) {
    public record ExerciseDetailsDto(
            String description,
            String imageUrl,
            String videoUrl,
            List<String> instructions,
            List<String> tips
    ) {
    }
}
