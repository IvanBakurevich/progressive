package com.github.ivanbakurevich.progressive.core.controller;

import com.github.ivanbakurevich.progressive.core.dto.*;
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

@Tag(name = "Exercises", description = "Управление упражнениями и их деталями")
@RequestMapping("/api/v1/exercises")
@PreAuthorize("isAuthenticated() and @auth.isAnyRole(#root)")
public interface ExerciseController {

    @Operation(summary = "Получить список упражнений с пагинацией и фильтрами")
    @GetMapping
    Page<ExerciseShortDto> getAllExercisesPageable(
            @ParameterObject Pageable pageable,
            @ParameterObject ExerciseFilter filter
    );

    @Operation(summary = "Получить полную информацию упражнения по ID")
    @GetMapping("/{id}")
    ExerciseFullDto getExerciseWithDetailsById(
            @Parameter(description = "ID упражнения") @PathVariable Long id
    );

    @Operation(summary = "Создать новое упражнение со всеми деталями")
    @ApiResponse(responseCode = "201", description = "Упражнение успешно создано")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    ExerciseFullDto createExercise(@RequestBody ExerciseCreateDto createDto);

    @Operation(summary = "Частично обновить упражнение или его детали")
    @PatchMapping("/{id}")
    ExerciseFullDto updateExercise(
            @PathVariable Long id,
            @RequestBody ExerciseUpdateDto dto
    );

    @Operation(summary = "Удалить упражнение и все связанные с ним детали")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    void deleteExerciseById(@Parameter(description = "ID упражнения") @PathVariable Long id);
}
