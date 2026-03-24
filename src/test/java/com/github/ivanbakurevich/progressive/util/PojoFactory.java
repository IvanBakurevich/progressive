package com.github.ivanbakurevich.progressive.util;

import com.github.ivanbakurevich.progressive.entity.Exercise;
import com.github.ivanbakurevich.progressive.enums.DifficultyLevel;
import lombok.experimental.UtilityClass;

@UtilityClass
public class PojoFactory {

    public Exercise createExercise(DifficultyLevel level) {
        Exercise exercise = new Exercise();
        exercise.setDifficulty(level);
        return exercise;
    }
}
