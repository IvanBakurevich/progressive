package com.github.ivanbakurevich.progressive.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum WorkoutStatus {

    DRAFT("В разработке"),
    PUBLISHED("Общедоступная"),
    ARCHIVED("Скрыта");

    private final String name;
}
