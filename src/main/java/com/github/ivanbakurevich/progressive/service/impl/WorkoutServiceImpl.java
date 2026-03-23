package com.github.ivanbakurevich.progressive.service.impl;

import com.github.ivanbakurevich.progressive.dto.WorkoutCreateDto;
import com.github.ivanbakurevich.progressive.dto.WorkoutFilter;
import com.github.ivanbakurevich.progressive.dto.WorkoutFullDto;
import com.github.ivanbakurevich.progressive.dto.WorkoutShortDto;
import com.github.ivanbakurevich.progressive.entity.Workout;
import com.github.ivanbakurevich.progressive.mapper.WorkoutMapper;
import com.github.ivanbakurevich.progressive.repository.WorkoutRepository;
import com.github.ivanbakurevich.progressive.repository.specification.WorkoutSpecifications;
import com.github.ivanbakurevich.progressive.service.WorkoutService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.stream.Stream;

@Service
@Slf4j
@RequiredArgsConstructor
public class WorkoutServiceImpl implements WorkoutService {

    private final WorkoutRepository workoutRepository;
    private final WorkoutMapper workoutMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<WorkoutShortDto> getAllWorkoutsPageable(Pageable pageable, WorkoutFilter filter) {
        log.info("Fetching workouts page with filter: {}, pagination: {}", filter, pageable);
        Specification<Workout> specification = buildSpecification(filter);

        Page<WorkoutShortDto> result = workoutRepository.findAll(specification, pageable)
                .map(workoutMapper::toDto);
        log.debug("Found {} workouts on the current page", result.getNumberOfElements());
        return result;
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

    private Specification<Workout> buildSpecification(WorkoutFilter filter) {
        log.debug("Building dynamic specification for filter: {}", filter);
        return Stream.of(
                        WorkoutSpecifications.nameLike(filter.name()),
                        WorkoutSpecifications.hasAnyTypeIn(filter.types()),
                        WorkoutSpecifications.hasAnyDifficultyIn(filter.difficulties()),
                        WorkoutSpecifications.hasAnyStatusIn(filter.statuses()),
                        WorkoutSpecifications.itemsCountInRange(filter.minItemsCount(), filter.maxItemsCount()),
                        WorkoutSpecifications.hasOnlyAllowedEquipment(filter.equipmentIds())
                )
                .filter(Objects::nonNull)
                .reduce(Specification.unrestricted(), Specification::and);
    }
}
