package com.github.ivanbakurevich.progressive.core.controller.impl;

import com.github.ivanbakurevich.progressive.core.controller.WorkoutController;
import com.github.ivanbakurevich.progressive.core.dto.WorkoutCreateDto;
import com.github.ivanbakurevich.progressive.core.dto.WorkoutFilter;
import com.github.ivanbakurevich.progressive.core.dto.WorkoutFullDto;
import com.github.ivanbakurevich.progressive.core.dto.WorkoutShortDto;
import com.github.ivanbakurevich.progressive.core.service.WorkoutService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Slf4j
public class WorkoutControllerImpl implements WorkoutController {

    private final WorkoutService workoutService;

    @Override
    public Page<WorkoutShortDto> getAllWorkoutsPageable(Pageable pageable, WorkoutFilter filter) {
        log.info("REST request to get Workouts page. Filter: {}, Pageable: {}", filter, pageable);
        return workoutService.getAllWorkoutsPageable(pageable, filter);
    }

    @Override
    public WorkoutFullDto getWorkoutById(Long id) {
        log.info("REST request to get workout by id: {}", id);
        return workoutService.getWorkoutById(id);
    }

    @Override
    public WorkoutFullDto createWorkout(@Valid WorkoutCreateDto workoutCreateDto) {
        log.info("REST request to create workout: {}", workoutCreateDto.name());
        return workoutService.createWorkout(workoutCreateDto);
    }

    @Override
    public void publishWorkout(Long id) {
        log.info("REST request to publish workout id: {}", id);
        workoutService.publishWorkout(id);
    }

    @Override
    public void archiveWorkout(Long id) {
        log.info("REST request to archive workout id: {}", id);
        workoutService.archiveWorkout(id);
    }

    @Override
    public void deleteWorkoutById(Long id) {
        log.info("REST request to delete workout id: {}", id);
        workoutService.deleteWorkoutById(id);
    }
}
