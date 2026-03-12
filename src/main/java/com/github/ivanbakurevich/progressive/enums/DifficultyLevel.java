package com.github.ivanbakurevich.progressive.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum DifficultyLevel {
    BASIC("Базовый"),
    INTERMEDIATE("Средний"),
    ADVANCED("Продвинутый");

    private final String name;
}
