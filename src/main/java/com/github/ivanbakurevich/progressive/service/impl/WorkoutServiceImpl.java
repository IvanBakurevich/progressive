package com.github.ivanbakurevich.progressive.service.impl;

import com.github.ivanbakurevich.progressive.dto.WorkoutCreateDto;
import com.github.ivanbakurevich.progressive.dto.WorkoutFilter;
import com.github.ivanbakurevich.progressive.dto.WorkoutFullDto;
import com.github.ivanbakurevich.progressive.dto.WorkoutShortDto;
import com.github.ivanbakurevich.progressive.service.WorkoutService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
//TODO task: impl
public class WorkoutServiceImpl implements WorkoutService {
    @Override
    @Transactional(readOnly = true)
    public Page<WorkoutShortDto> getAllWorkoutsPageable(Pageable pageable, WorkoutFilter filter) {
        return Page.empty(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public WorkoutFullDto getWorkoutById(Long id) {
        return null;
    }

    @Override
    @Transactional
    public WorkoutFullDto createWorkout(WorkoutCreateDto dto) {
        return null;
    }

    @Override
    @Transactional
    public void publishWorkout(Long id) {

    }

    @Override
    @Transactional
    public void archiveWorkout(Long id) {

    }

    @Override
    @Transactional
    public void deleteWorkoutById(Long id) {

    }
}
