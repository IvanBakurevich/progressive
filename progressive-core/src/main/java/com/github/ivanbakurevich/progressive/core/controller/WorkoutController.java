package com.github.ivanbakurevich.progressive.core.controller;

import com.github.ivanbakurevich.progressive.core.dto.WorkoutCreateDto;
import com.github.ivanbakurevich.progressive.core.dto.WorkoutFilter;
import com.github.ivanbakurevich.progressive.core.dto.WorkoutFullDto;
import com.github.ivanbakurevich.progressive.core.dto.WorkoutShortDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Workouts", description = "Управление программами тренировок")
@RequestMapping("api/v1/workouts")
@PreAuthorize("isAuthenticated() and @auth.isAnyRole(#root)")
public interface WorkoutController {

    @Operation(summary = "Получить список тренировок с пагинацией и фильтрами", description = "Возвращает краткую информацию о тренировках")
    @GetMapping
    Page<WorkoutShortDto> getAllWorkoutsPageable(
            @Parameter(description = "Параметры пагинации") @ParameterObject Pageable pageable,
            @Parameter(description = "Фильтры") @ParameterObject WorkoutFilter filter
    );

    @Operation(summary = "Получить полную информацию о тренировке по ID")
    @ApiResponse(responseCode = "200", description = "Тренировка найдена")
    @ApiResponse(responseCode = "404", description = "Тренировка не найдена")
    @GetMapping("/{id}")
    WorkoutFullDto getWorkoutById(@Parameter(description = "ID тренировки") @PathVariable Long id);

    @Operation(summary = "Создать новый черновик тренировки",
            description = "Создает тренировку со статусом DRAFT. Сложность рассчитывается автоматически, если не указана.")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    WorkoutFullDto createWorkout(@RequestBody WorkoutCreateDto workoutCreateDto);

    @Operation(summary = "Опубликовать тренировку", description = "Меняет статус тренировки на PUBLISHED")
    @PostMapping("/{id}/publish")
    void publishWorkout(@Parameter(description = "ID тренировки") @PathVariable Long id);

    @Operation(summary = "Заархивировать тренировку", description = "Меняет статус тренировки на ARCHIVED")
    @PostMapping("/{id}/archive")
    void archiveWorkout(@Parameter(description = "ID тренировки") @PathVariable Long id);

    @Operation(summary = "Удалить тренировку")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    void deleteWorkoutById(@Parameter(description = "ID тренировки") @PathVariable Long id);
}
