package com.github.ivanbakurevich.progressive.core.dto;

import com.github.ivanbakurevich.progressive.core.enums.DifficultyLevel;
import com.github.ivanbakurevich.progressive.core.enums.MuscleGroup;
import com.github.ivanbakurevich.progressive.core.enums.WorkoutStatus;
import com.github.ivanbakurevich.progressive.core.enums.WorkoutType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

@Schema(description = "Фильтр для поиска тренировок")
public record WorkoutFilter(
        @Schema(description = "Поиск по названию")
        String name,
        @Schema(description = "Набор типов тренировок (выбор нескольких)")
        Set<WorkoutType> types,
        @Schema(description = "Набор уровней сложности")
        Set<DifficultyLevel> difficulties,
        @Schema(description = "Набор статусов")
        Set<WorkoutStatus> statuses,
        @Schema(description = "ID инвентаря, который есть в наличии")
        Set<Long> equipmentIds,
        @Schema(description = "Мин. кол-во упражнений (включительно)")
        Integer minItemsCount,
        @Schema(description = "Макс. кол-во упражнений (включительно)")
        Integer maxItemsCount,
        @Schema(description = "Целевые группы мышц. Будут показаны тренировки, содержащие ВСЕ выбранные группы одновременно")
        Set<MuscleGroup> muscleGroups
) {
}
