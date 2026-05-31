package com.github.ivanbakurevich.progressive.core.integration.slice.repository.specification;

import com.github.ivanbakurevich.progressive.core.annotation.Slice;
import com.github.ivanbakurevich.progressive.core.entity.Exercise;
import com.github.ivanbakurevich.progressive.core.enums.DifficultyLevel;
import com.github.ivanbakurevich.progressive.core.enums.MeasurementType;
import com.github.ivanbakurevich.progressive.core.enums.MuscleGroup;
import com.github.ivanbakurevich.progressive.core.repository.ExerciseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;
import java.util.Set;

@DataJpaTest
@Slice
@DisplayName("Slice: ExerciseSpecification test")
class ExerciseSpecificationTest {

    @Autowired
    private ExerciseRepository exerciseRepository;

    @BeforeEach
    void setUp() {
        Exercise pushUp = new Exercise();
        pushUp.setName("Push Up");
        pushUp.setDifficulty(DifficultyLevel.BEGINNER);
        pushUp.setMuscleGroups(Set.of(MuscleGroup.CHEST));
        pushUp.setMeasurementType(MeasurementType.REPS);

        Exercise pullUp = new Exercise();
        pullUp.setName("Pull Up");
        pullUp.setDifficulty(DifficultyLevel.ADVANCED);
        pullUp.setMuscleGroups(Set.of(MuscleGroup.BACK));
        pullUp.setMeasurementType(MeasurementType.REPS);

        exerciseRepository.saveAll(List.of(pushUp, pullUp));
    }

    //TODO implement slice test for specification
    @Test
    void fromFilter_WhenEmpty_ShouldReturnAll() {
    }
}
