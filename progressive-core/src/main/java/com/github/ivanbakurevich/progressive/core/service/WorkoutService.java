package com.github.ivanbakurevich.progressive.core.service;

import com.github.ivanbakurevich.progressive.core.dto.WorkoutCreateDto;
import com.github.ivanbakurevich.progressive.core.dto.WorkoutFilter;
import com.github.ivanbakurevich.progressive.core.dto.WorkoutFullDto;
import com.github.ivanbakurevich.progressive.core.dto.WorkoutShortDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface WorkoutService {
    Page<WorkoutShortDto> getAllWorkoutsPageable(Pageable pageable, WorkoutFilter filter);

    WorkoutFullDto getWorkoutById(Long id);

    WorkoutFullDto createWorkout(WorkoutCreateDto dto);

    void publishWorkout(Long id);

    void archiveWorkout(Long id);

    void deleteWorkoutById(Long id);
}
