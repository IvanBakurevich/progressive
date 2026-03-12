package com.github.ivanbakurevich.progressive.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum MuscleGroup {
    // Грудь
    CHEST("Грудные"),

    // Спина
    BACK("Спина"),
    LATS("Широчайшие"),
    TRAPS("Трапеции"),

    // Ноги
    QUADRICEPS("Квадрицепсы"),
    HAMSTRINGS("Бицепс бедра"),
    GLUTES("Ягодицы"),
    CALVES("Икры"),

    // Плечи
    SHOULDERS("Плечи"),

    // Руки
    BICEPS("Бицепс"),
    TRICEPS("Трицепс"),
    FOREARMS("Предплечья"),

    // Кор
    ABS("Пресс"),
    LOWER_BACK("Поясница"),

    // Кардио
    CARDIO("Кардио");

    private final String name;

}
