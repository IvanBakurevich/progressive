package com.github.ivanbakurevich.progressive.service;

import com.github.ivanbakurevich.progressive.dto.WorkoutCreateDto;
import com.github.ivanbakurevich.progressive.dto.WorkoutFilter;
import com.github.ivanbakurevich.progressive.dto.WorkoutFullDto;
import com.github.ivanbakurevich.progressive.dto.WorkoutShortDto;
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
