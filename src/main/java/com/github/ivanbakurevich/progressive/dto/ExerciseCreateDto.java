package com.github.ivanbakurevich.progressive.dto;

import com.github.ivanbakurevich.progressive.enums.DifficultyLevel;
import com.github.ivanbakurevich.progressive.enums.ExerciseType;
import com.github.ivanbakurevich.progressive.enums.MuscleGroup;
import com.github.ivanbakurevich.progressive.enums.TrainingPhase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;
import java.util.Set;

public record ExerciseCreateDto(
        @NotBlank @Size(max = 255) String name,
        @NotNull ExerciseType type,
        @NotNull DifficultyLevel difficulty,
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
            List<@NotBlank String> tips
    ) {
    }
}
