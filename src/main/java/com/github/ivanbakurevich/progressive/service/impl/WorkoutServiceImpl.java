package com.github.ivanbakurevich.progressive.service.impl;

import com.github.ivanbakurevich.progressive.dto.WorkoutCreateDto;
import com.github.ivanbakurevich.progressive.dto.WorkoutFilter;
import com.github.ivanbakurevich.progressive.dto.WorkoutFullDto;
import com.github.ivanbakurevich.progressive.dto.WorkoutShortDto;
import com.github.ivanbakurevich.progressive.entity.Equipment;
import com.github.ivanbakurevich.progressive.entity.Exercise;
import com.github.ivanbakurevich.progressive.entity.Workout;
import com.github.ivanbakurevich.progressive.entity.WorkoutItem;
import com.github.ivanbakurevich.progressive.enums.DifficultyLevel;
import com.github.ivanbakurevich.progressive.enums.MuscleGroup;
import com.github.ivanbakurevich.progressive.enums.WorkoutStatus;
import com.github.ivanbakurevich.progressive.exception.EntityNotFoundException;
import com.github.ivanbakurevich.progressive.mapper.WorkoutMapper;
import com.github.ivanbakurevich.progressive.repository.ExerciseRepository;
import com.github.ivanbakurevich.progressive.repository.WorkoutRepository;
import com.github.ivanbakurevich.progressive.repository.specification.WorkoutSpecifications;
import com.github.ivanbakurevich.progressive.service.WorkoutDifficultyCalculator;
import com.github.ivanbakurevich.progressive.service.WorkoutService;
import com.github.ivanbakurevich.progressive.util.ValidationUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Slf4j
@RequiredArgsConstructor
public class WorkoutServiceImpl implements WorkoutService {

    private final WorkoutRepository workoutRepository;
    private final ExerciseRepository exerciseRepository;
    private final WorkoutMapper workoutMapper;
    private final WorkoutDifficultyCalculator workoutDifficultyCalculator;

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
        log.info("Creating new workout draft: {}", dto.name());
        Workout workout = workoutMapper.toEntity(dto);
        workout.setStatus(WorkoutStatus.DRAFT);

        List<Long> exerciseIds = dto.items().stream()
                .map(WorkoutCreateDto.WorkoutItemCreateDto::exerciseId)
                .toList();

        List<Exercise> foundExercises = exerciseRepository.findAllWithEquipmentMuscleGroupsByIdIn(exerciseIds);
        ValidationUtils.verifyAllIdsFound(foundExercises, exerciseIds, "Exercise");
        Map<Long, Exercise> exerciseMap = foundExercises.stream()
                .collect(Collectors.toMap(Exercise::getId, Function.identity()));
        // Порядок в workout.getItems() соответствует порядку в dto.items() из-за LinkedHashSet
        linkExercisesToItems(workout, exerciseMap, dto.items());

        if (workout.getDifficulty() == null) {
            DifficultyLevel calculated = workoutDifficultyCalculator.calculateDifficulty(foundExercises);
            log.debug("Auto-calculated difficulty for workout: {}", calculated);
            workout.setDifficulty(calculated);
        }

        Set<Equipment> aggregatedEquipment = foundExercises.stream()
                .flatMap(e -> e.getEquipment().stream())
                .collect(Collectors.toSet());
        workout.setEquipment(aggregatedEquipment);

        Set<MuscleGroup> aggregatedMuscleGroups = foundExercises.stream()
                .flatMap(e -> e.getMuscleGroups().stream())
                .collect(Collectors.toSet());
        workout.setMuscleGroups(aggregatedMuscleGroups);

        Workout saved = workoutRepository.save(workout);
        log.info("Successfully created workout with id: {}", saved.getId());
        return workoutMapper.toFullDto(saved);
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
                        WorkoutSpecifications.hasOnlyAllowedEquipment(filter.equipmentIds()),
                        WorkoutSpecifications.hasAllMuscleGroups(filter.muscleGroups())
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

    private void linkExercisesToItems(Workout workout,
                                      Map<Long, Exercise> exerciseMap,
                                      List<WorkoutCreateDto.WorkoutItemCreateDto> itemDtos) {
        int index = 0;
        for (WorkoutItem item : workout.getItems()) {
            Long exId = itemDtos.get(index).exerciseId();
            item.setExercise(exerciseMap.get(exId));
            index++;
        }
    }
}
