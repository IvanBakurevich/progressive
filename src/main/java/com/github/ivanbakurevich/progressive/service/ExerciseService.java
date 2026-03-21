package com.github.ivanbakurevich.progressive.service;

import com.github.ivanbakurevich.progressive.dto.ExerciseCreateDto;
import com.github.ivanbakurevich.progressive.dto.ExerciseFilter;
import com.github.ivanbakurevich.progressive.dto.ExerciseFullDto;
import com.github.ivanbakurevich.progressive.dto.ExerciseShortDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ExerciseService {
    Page<ExerciseShortDto> getAllExercisesPageable(Pageable pageable, ExerciseFilter filter);

    ExerciseFullDto getExerciseWithDetailsById(Long id);

    ExerciseFullDto createExercise(ExerciseCreateDto exerciseCreateDto);

    void deleteExerciseById(Long id);
}
