package com.github.ivanbakurevich.progressive.dto;

import com.github.ivanbakurevich.progressive.enums.DifficultyLevel;
import com.github.ivanbakurevich.progressive.enums.TrainingPhase;
import com.github.ivanbakurevich.progressive.enums.WorkoutStatus;
import com.github.ivanbakurevich.progressive.enums.WorkoutType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Полная информация о тренировке")
public record WorkoutFullDto(
        @Schema(description = "ID тренировки", example = "100")
        Long id,
        @Schema(description = "Название программы", example = "Силовая: Грудь и Трицепс")
        String name,
        @Schema(description = "Подробное описание и цели тренировки", example = "Базовая тренировка на верх тела...")
        String description,
        @Schema(description = "Тип тренировки")
        WorkoutType type,
        @Schema(description = "Уровень сложности (рассчитанный или заданный)")
        DifficultyLevel difficulty,
        @Schema(description = "Текущий статус жизненного цикла")
        WorkoutStatus status,
        @Schema(description = "Список необходимого оборудования для всей тренировки")
        List<EquipmentDto> equipment,
        @Schema(description = "Список упражнений в плане")
        List<WorkoutItemFullDto> items
) {
    @Schema(description = "Данные конкретного упражнения внутри тренировки")
    public record WorkoutItemFullDto(
            @Schema(description = "ID записи в плане", example = "501")
            Long id,
            @Schema(description = "Данные упражнения из справочника")
            ExerciseShortDto exercise,
            @Schema(description = "Порядковый номер в тренировке", example = "1")
            Integer position,
            @Schema(description = "Фаза (блок) тренировки")
            TrainingPhase phase,
            @Schema(description = "Список запланированных подходов")
            List<WorkoutSetDto> sets
    ) {}

    @Schema(description = "Данные конкретного подхода")
    public record WorkoutSetDto(
            @Schema(description = "ID подхода", example = "1001")
            Long id,
            @Schema(description = "Номер подхода в упражнении", example = "1")
            Integer position,
            @Schema(description = "Рабочий вес в кг", example = "50.5")
            Double weight,
            @Schema(description = "Количество повторений", example = "12")
            Integer reps,
            @Schema(description = "Длительность в секундах", example = "60")
            Integer duration,
            @Schema(description = "Дистанция в метрах", example = "100")
            Integer distance,
            @Schema(description = "Выполнение до отказа (true/false)")
            Boolean toFailure,
            @Schema(description = "Время отдыха ПОСЛЕ этого подхода (сек)", example = "90")
            Integer restTime
    ) {}
}
