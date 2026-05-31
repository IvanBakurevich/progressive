package com.github.ivanbakurevich.progressive.core.unit.service;

import com.github.ivanbakurevich.progressive.core.annotation.Unit;
import com.github.ivanbakurevich.progressive.core.config.properties.WorkoutDifficultyProperties;
import com.github.ivanbakurevich.progressive.core.entity.Exercise;
import com.github.ivanbakurevich.progressive.core.enums.DifficultyLevel;
import com.github.ivanbakurevich.progressive.core.service.WorkoutDifficultyCalculator;
import com.github.ivanbakurevich.progressive.core.util.PojoFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static com.github.ivanbakurevich.progressive.core.enums.DifficultyLevel.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Unit
@DisplayName("Unit: WorkoutDifficultyCalculator test")
class WorkoutDifficultyCalculatorTest {

    private WorkoutDifficultyCalculator calculator;

    @BeforeEach
    void setUp() {
        WorkoutDifficultyProperties props = new WorkoutDifficultyProperties();
        props.setBeginnerWeight(0.0);
        props.setIntermediateWeight(1.0);
        props.setAdvancedWeight(2.0);
        props.setIntermediateThreshold(0.5);
        props.setAdvancedThreshold(1.5);

        calculator = new WorkoutDifficultyCalculator(props);
    }

    @Test
    @DisplayName("Empty exercise list -> BEGINNER")
    void calculate_EmptyList_ReturnsBeginner() {
        DifficultyLevel result = calculator.calculate(List.of());
        assertEquals(BEGINNER, result);
    }

    @Test
    @DisplayName("Average less than intermediate threshold -> BEGINNER")
    void calculate_AvgLessThanIntermediateThreshold_ReturnsBeginner() {
        List<Exercise> exercises = List.of(
                PojoFactory.createExercise(BEGINNER),
                PojoFactory.createExercise(BEGINNER),
                PojoFactory.createExercise(BEGINNER),
                PojoFactory.createExercise(INTERMEDIATE)

        );
        DifficultyLevel result = calculator.calculate(exercises);
        assertEquals(BEGINNER, result);
    }

    @Test
    @DisplayName("Average equals intermediate threshold -> INTERMEDIATE")
    void calculate_AvgEqualsIntermediateThreshold_ReturnsIntermediate() {
        List<Exercise> exercises = List.of(
                PojoFactory.createExercise(BEGINNER),
                PojoFactory.createExercise(BEGINNER),
                PojoFactory.createExercise(INTERMEDIATE),
                PojoFactory.createExercise(INTERMEDIATE)

        );
        DifficultyLevel result = calculator.calculate(exercises);
        assertEquals(INTERMEDIATE, result);
    }

    @Test
    @DisplayName("Average less than advanced threshold -> INTERMEDIATE")
    void calculate_AvgLessThanAdvancedThreshold_ReturnsIntermediate() {
        List<Exercise> exercises = List.of(
                PojoFactory.createExercise(INTERMEDIATE),
                PojoFactory.createExercise(INTERMEDIATE),
                PojoFactory.createExercise(INTERMEDIATE),
                PojoFactory.createExercise(ADVANCED)

        );
        DifficultyLevel result = calculator.calculate(exercises);
        assertEquals(INTERMEDIATE, result);
    }

    @Test
    @DisplayName("Average equals advanced threshold -> ADVANCED")
    void calculate_AvgEqualsAdvancedThreshold_ReturnsAdvanced() {
        List<Exercise> exercises = List.of(
                PojoFactory.createExercise(INTERMEDIATE),
                PojoFactory.createExercise(INTERMEDIATE),
                PojoFactory.createExercise(ADVANCED),
                PojoFactory.createExercise(ADVANCED)

        );
        DifficultyLevel result = calculator.calculate(exercises);
        assertEquals(ADVANCED, result);
    }

    @ParameterizedTest(name = "All exercises are {0} -> {0}")
    @MethodSource("provideSingleLevelExercises")
    @DisplayName("Identical exercise levels: Result matches input level")
    void calculate_IdenticalLevels_ReturnsMatchingDifficulty(DifficultyLevel level) {
        List<Exercise> exercises = List.of(
                PojoFactory.createExercise(level),
                PojoFactory.createExercise(level),
                PojoFactory.createExercise(level)
        );

        DifficultyLevel result = calculator.calculate(exercises);

        assertEquals(level, result);
    }

    private static Stream<DifficultyLevel> provideSingleLevelExercises() {
        return Stream.of(
                BEGINNER,
                INTERMEDIATE,
                ADVANCED
        );
    }
}
