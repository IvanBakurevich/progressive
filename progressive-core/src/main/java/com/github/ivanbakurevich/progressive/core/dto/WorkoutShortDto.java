package com.github.ivanbakurevich.progressive.core.dto;

import com.github.ivanbakurevich.progressive.core.enums.DifficultyLevel;
import com.github.ivanbakurevich.progressive.core.enums.MuscleGroup;
import com.github.ivanbakurevich.progressive.core.enums.WorkoutStatus;
import com.github.ivanbakurevich.progressive.core.enums.WorkoutType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.Set;

//TODO task: заполнить javadoc в энтитях и енамах
//TODO task: заполнить schema в дто для сваггера по примеру
@Schema(description = "Краткая информация о тренировке")
public record WorkoutShortDto(
        @Schema(description = "ID тренировки", example = "100")
        Long id,
        @Schema(description = "Название программы", example = "Силовая: Грудь и Трицепс")
        String name,
        @Schema(description = "Тип тренировки")
        WorkoutType type,
        @Schema(description = "Уровень сложности (рассчитанный или заданный)")
        DifficultyLevel difficulty,
        @Schema(description = "Текущий статус жизненного цикла")
        WorkoutStatus status,
        @Schema(description = "Общее количество упражнений в тренировке", example = "5")
        Integer itemsCount,
        @Schema(description = "Список необходимого оборудования для всей тренировки")
        List<EquipmentDto> equipment,
        @Schema(description = "Мышцы, задействованные в упражнениях тренировки")
        Set<MuscleGroup> muscleGroups
) {
}