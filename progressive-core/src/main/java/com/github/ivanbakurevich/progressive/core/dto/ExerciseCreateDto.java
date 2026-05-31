package com.github.ivanbakurevich.progressive.core.dto;

import com.github.ivanbakurevich.progressive.core.enums.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import org.hibernate.validator.constraints.URL;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Builder
public record ExerciseCreateDto(
        @NotBlank @Size(max = 255) String name,
        @NotNull ExerciseType type,
        @NotNull DifficultyLevel difficulty,
        @NotNull MeasurementType measurementType,
        Set<MuscleGroup> muscleGroups,
        Set<TrainingPhase> allowedPhases,
        Set<Long> equipmentIds,

        @Valid
        ExerciseDetailsCreateDto details
) {
    public record ExerciseDetailsCreateDto(
            @Size(max = 2048) String description,
            @URL @Size(max = 500) String imageUrl,
            @URL @Size(max = 500) String videoUrl,
            List<@NotBlank String> instructions,
            List<@NotBlank String> tips,
            Map<@NotNull ParameterKey, @NotNull Object> defaultParameters
    ) {
    }
}
