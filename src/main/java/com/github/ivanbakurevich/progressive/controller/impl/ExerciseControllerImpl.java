package com.github.ivanbakurevich.progressive.controller.impl;

import com.github.ivanbakurevich.progressive.controller.ExerciseController;
import com.github.ivanbakurevich.progressive.dto.ExerciseFilter;
import com.github.ivanbakurevich.progressive.dto.ExerciseFullDto;
import com.github.ivanbakurevich.progressive.dto.ExerciseShortDto;
import com.github.ivanbakurevich.progressive.service.ExerciseService;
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
}
