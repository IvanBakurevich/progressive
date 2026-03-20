package com.github.ivanbakurevich.progressive.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum TrainingPhase {
    WARM_UP("Разминка"),
    MAIN("Основное"),
    ACCESSORY("Вспомогательное"),
    COOLDOWN("Заминка");

    private final String name;
}
