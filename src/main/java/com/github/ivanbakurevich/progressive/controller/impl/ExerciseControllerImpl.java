package com.github.ivanbakurevich.progressive.controller.impl;

import com.github.ivanbakurevich.progressive.controller.ExerciseController;
import com.github.ivanbakurevich.progressive.dto.ExerciseCreateDto;
import com.github.ivanbakurevich.progressive.dto.ExerciseFilter;
import com.github.ivanbakurevich.progressive.dto.ExerciseFullDto;
import com.github.ivanbakurevich.progressive.dto.ExerciseShortDto;
import com.github.ivanbakurevich.progressive.service.ExerciseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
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
    @ResponseStatus(HttpStatus.CREATED)
    public ExerciseFullDto createExerciseWithDetails(@Valid ExerciseCreateDto createDto) {
        log.info("REST request to create Exercise: {}", createDto.name());
        return exerciseService.createExercise(createDto);
    }

    @Override
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteExerciseById(Long id) {
        log.info("REST request to delete exercise with ID: {}", id);
        exerciseService.deleteExerciseById(id);

    }
}
