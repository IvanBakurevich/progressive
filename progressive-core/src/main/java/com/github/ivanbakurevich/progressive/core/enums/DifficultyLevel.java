package com.github.ivanbakurevich.progressive.core.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum DifficultyLevel {
    BEGINNER("Базовый"),
    INTERMEDIATE("Средний"),
    ADVANCED("Продвинутый");

    private final String name;
}
