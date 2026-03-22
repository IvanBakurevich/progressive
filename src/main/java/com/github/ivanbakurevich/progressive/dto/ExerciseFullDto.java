package com.github.ivanbakurevich.progressive.dto;

import com.github.ivanbakurevich.progressive.enums.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

public record ExerciseFullDto(
        Long id,
        String name,
        ExerciseType type,
        DifficultyLevel difficulty,
        Set<MuscleGroup> muscleGroups,
        MeasurementType measurementType,
        Set<TrainingPhase> trainingPhases,
        List<EquipmentDto> equipment,
        ExerciseDetailsDto details
) {
    public record ExerciseDetailsDto(
            String description,
            String imageUrl,
            String videoUrl,
            List<String> instructions,
            List<String> tips,
            Map<ParameterKey, Object> defaultParameters
    ) {
    }
}
