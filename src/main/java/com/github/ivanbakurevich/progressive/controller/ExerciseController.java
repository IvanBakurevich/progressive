package com.github.ivanbakurevich.progressive.controller;

import com.github.ivanbakurevich.progressive.dto.ExerciseCreateDto;
import com.github.ivanbakurevich.progressive.dto.ExerciseFilter;
import com.github.ivanbakurevich.progressive.dto.ExerciseFullDto;
import com.github.ivanbakurevich.progressive.dto.ExerciseShortDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Exercises", description = "Управление упражнениями и их деталями")
@RequestMapping("/api/v1/exercises")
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

    @Operation(summary = "Создать новое упражнение")
    @PostMapping
    ExerciseFullDto createExerciseWithDetails(@RequestBody ExerciseCreateDto createDto);

    @Operation(summary = "Удалить упражнение",
            description = "Удаляет упражнение со связанными с ним сущностями: детали, инструкции, советы")
    @DeleteMapping("/{id}")
    void deleteExerciseById(@Parameter(description = "ID упражнения") @PathVariable Long id);
}
