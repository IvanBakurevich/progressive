package com.github.ivanbakurevich.progressive.core.enums;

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
    LEGS("Ноги"),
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
    CORE("Кор (мышцы центра)"),

    FULL_BODY("Все тело"),

    // Кардио
    CARDIO("Кардио");

    private final String name;

}
