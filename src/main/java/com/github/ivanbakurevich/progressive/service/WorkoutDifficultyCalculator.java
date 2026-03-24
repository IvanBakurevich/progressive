package com.github.ivanbakurevich.progressive.service;

import com.github.ivanbakurevich.progressive.config.properties.WorkoutDifficultyProperties;
import com.github.ivanbakurevich.progressive.entity.Exercise;
import com.github.ivanbakurevich.progressive.enums.DifficultyLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
@RequiredArgsConstructor
@Slf4j
public class WorkoutDifficultyCalculator {

    private final WorkoutDifficultyProperties properties;

    public DifficultyLevel calculateDifficulty(Collection<Exercise> exercises) {
        if (exercises.isEmpty()) return DifficultyLevel.BEGINNER;

        double average = exercises.stream()
                .mapToDouble(this::getWeightForLevel)
                .average()
                .orElse(0.0);

        log.debug("Calculated workout difficulty weight: {}", average);
        if (average >= properties.getAdvancedThreshold()) return DifficultyLevel.ADVANCED;
        if (average >= properties.getIntermediateThreshold()) return DifficultyLevel.INTERMEDIATE;
        return DifficultyLevel.BEGINNER;
    }

    private double getWeightForLevel(Exercise exercise) {
        return switch (exercise.getDifficulty()) {
            case BEGINNER -> properties.getBeginnerWeight();
            case INTERMEDIATE -> properties.getIntermediateWeight();
            case ADVANCED -> properties.getAdvancedWeight();
        };

    }
}
