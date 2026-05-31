package com.github.ivanbakurevich.progressive.core.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.github.ivanbakurevich.progressive.core.enums.DifficultyLevel;
import com.github.ivanbakurevich.progressive.core.enums.TrainingPhase;
import com.github.ivanbakurevich.progressive.core.enums.WorkoutType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public record WorkoutCreateDto(
        @NotBlank @Size(max = 255) String name,
        @Size(max = 2048) String description,

        @Schema(defaultValue = "CLASSIC")
        WorkoutType type,

        @Schema(description = "Optional. Can be calculated automatically")
        DifficultyLevel difficulty,

        @NotEmpty(message = "Workout must contain at least one exercise")
        @Valid List<WorkoutItemCreateDto> items
) {

    public WorkoutCreateDto {
        if (type == null) type = WorkoutType.CLASSIC;
    }

    public record WorkoutItemCreateDto(
            @NotNull Long exerciseId,
            @NotNull TrainingPhase phase,
            @NotEmpty(message = "Each exercise must have at least one set")
            @Valid List<WorkoutSetCreateDto> sets
    ) {}

    public record WorkoutSetCreateDto(
            @Positive Double weight,
            @Positive Integer reps,
            @Positive Integer duration,
            @Positive Integer distance,
            Boolean toFailure,

            @NotNull(message = "Rest time must be specified (can be 0)")
            @PositiveOrZero Integer restTime
    ) {

        public WorkoutSetCreateDto {
            if (toFailure == null) toFailure = false;
        }

        @JsonIgnore
        @AssertTrue(message = "At least one performance metric (reps, duration, distance or toFailure) must be specified")
        public boolean hasAtLeastOneValidPerformanceMetric() {
            return (reps != null && reps > 0) ||
                    (duration != null && duration > 0) ||
                    (distance != null && distance > 0) ||
                    toFailure;
        }
    }
}


