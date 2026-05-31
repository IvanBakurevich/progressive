package com.github.ivanbakurevich.progressive.core.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ExerciseType {
    STRENGTH("Силовое"),
    CARDIO("Кардио"),
    STRETCHING("Растяжка"),
    BODYWEIGHT("Собственный вес"),
    STATIC("Статическое");

    private final String name;
}
