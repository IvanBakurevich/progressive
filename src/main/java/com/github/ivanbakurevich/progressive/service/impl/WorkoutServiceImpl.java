package com.github.ivanbakurevich.progressive.service.impl;

import com.github.ivanbakurevich.progressive.dto.WorkoutCreateDto;
import com.github.ivanbakurevich.progressive.dto.WorkoutFilter;
import com.github.ivanbakurevich.progressive.dto.WorkoutFullDto;
import com.github.ivanbakurevich.progressive.dto.WorkoutShortDto;
import com.github.ivanbakurevich.progressive.entity.Workout;
import com.github.ivanbakurevich.progressive.enums.WorkoutStatus;
import com.github.ivanbakurevich.progressive.exception.EntityNotFoundException;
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
        log.info("Fetching full workout details for id: {}", id);
        return workoutRepository.findWithFullDetailsById(id)
                .map(workoutMapper::toFullDto)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Workout with id %s not found", id)));
    }

    @Override
    @Transactional
    public WorkoutFullDto createWorkout(WorkoutCreateDto dto) {
        return null;
    }

    @Override
    @Transactional
    public void publishWorkout(Long id) {
        log.info("Publishing workout with id: {}", id);
        updateStatus(id, WorkoutStatus.PUBLISHED, "Publishing");
        log.info("Successfully published workout with id: {}", id);
    }

    @Override
    @Transactional
    public void archiveWorkout(Long id) {
        log.info("Archiving workout with id: {}", id);
        updateStatus(id, WorkoutStatus.ARCHIVED, "Archiving");
        log.info("Successfully archived workout with id: {}", id);

    }

    @Override
    @Transactional
    public void deleteWorkoutById(Long id) {
        log.info("Deleting workout with id: {}", id);
        if (!workoutRepository.existsById(id)) {
            throw new EntityNotFoundException(String.format("Workout with id %s not found", id));
        }
        workoutRepository.deleteById(id);
        log.info("Successfully deleted workout with id: {}", id);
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

    private void updateStatus(Long id, WorkoutStatus newStatus, String operation) {
        Workout workout = workoutRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format("%s failed. Workout with id %s not found", operation, id)));
        workout.setStatus(newStatus);
    }
}
