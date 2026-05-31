package com.github.ivanbakurevich.progressive.core.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum WorkoutType {

    CLASSIC("Упражнения по порядку"),
    CIRCUIT("Круговая тренировка");

    private final String name;
}
