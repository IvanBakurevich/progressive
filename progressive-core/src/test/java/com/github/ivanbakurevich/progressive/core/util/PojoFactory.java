package com.github.ivanbakurevich.progressive.core.util;

import com.github.ivanbakurevich.progressive.core.entity.Exercise;
import com.github.ivanbakurevich.progressive.core.enums.DifficultyLevel;
import lombok.experimental.UtilityClass;

@UtilityClass
public class PojoFactory {

    public Exercise createExercise(DifficultyLevel level) {
        Exercise exercise = new Exercise();
        exercise.setDifficulty(level);
        return exercise;
    }
}
