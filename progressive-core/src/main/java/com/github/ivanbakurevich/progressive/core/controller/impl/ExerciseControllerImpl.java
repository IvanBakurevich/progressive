package com.github.ivanbakurevich.progressive.core.controller.impl;

import com.github.ivanbakurevich.progressive.core.controller.ExerciseController;
import com.github.ivanbakurevich.progressive.core.dto.*;
import com.github.ivanbakurevich.progressive.core.service.ExerciseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Slf4j
public class ExerciseControllerImpl implements ExerciseController {

    private final ExerciseService exerciseService;

    @Override
    public Page<ExerciseShortDto> getAllExercisesPageable(Pageable pageable, ExerciseFilter filter) {
        log.info("REST request to get Exercises page. Filter: {}, Pageable: {}", filter, pageable);
        return exerciseService.getAllExercisesPageable(pageable, filter);
    }

    @Override
    public ExerciseFullDto getExerciseWithDetailsById(Long id) {
        log.info("REST request to get full Exercise details for ID: {}", id);
        return exerciseService.getExerciseWithDetailsById(id);
    }

    @Override
    public ExerciseFullDto createExercise(@Valid ExerciseCreateDto createDto) {
        log.info("REST request to create Exercise: {}", createDto.name());
        return exerciseService.createExercise(createDto);
    }

    @Override
    public ExerciseFullDto updateExercise(Long id, @Valid ExerciseUpdateDto dto) {
        log.info("REST request to update exercise with id: {}", id);
        return exerciseService.updateExercise(id, dto);
    }

    @Override
    public void deleteExerciseById(Long id) {
        log.info("REST request to delete exercise with ID: {}", id);
        exerciseService.deleteExerciseById(id);

    }
}
