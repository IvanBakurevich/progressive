package com.github.ivanbakurevich.progressive.service.impl;

import com.github.ivanbakurevich.progressive.dto.*;
import com.github.ivanbakurevich.progressive.entity.Equipment;
import com.github.ivanbakurevich.progressive.entity.Exercise;
import com.github.ivanbakurevich.progressive.entity.ExerciseDetails;
import com.github.ivanbakurevich.progressive.enums.MeasurementType;
import com.github.ivanbakurevich.progressive.exception.AlreadyExistsException;
import com.github.ivanbakurevich.progressive.exception.EntityNotFoundException;
import com.github.ivanbakurevich.progressive.mapper.ExerciseMapper;
import com.github.ivanbakurevich.progressive.repository.EquipmentRepository;
import com.github.ivanbakurevich.progressive.repository.ExerciseRepository;
import com.github.ivanbakurevich.progressive.repository.specification.ExerciseSpecifications;
import com.github.ivanbakurevich.progressive.service.ExerciseService;
import com.github.ivanbakurevich.progressive.util.ValidationUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Stream;

@Service
@Slf4j
@RequiredArgsConstructor
public class ExerciseServiceImpl implements ExerciseService {

    private final ExerciseRepository exerciseRepository;
    private final EquipmentRepository equipmentRepository;
    private final ExerciseMapper exerciseMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<ExerciseShortDto> getAllExercisesPageable(Pageable pageable, ExerciseFilter filter) {
        log.info("Fetching exercises page with filter: {}, pagination: {}", filter, pageable);
        Specification<Exercise> specification = buildSpecification(filter);

        Page<ExerciseShortDto> result = exerciseRepository.findAll(specification, pageable)
                .map(exerciseMapper::toDto);
        log.debug("Found {} exercises on the current page", result.getNumberOfElements());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public ExerciseFullDto getExerciseWithDetailsById(Long id) {
        log.info("Fetching full exercise details for id: {}", id);
        return exerciseRepository.findWithFullDetailsById(id)
                .map(exerciseMapper::toFullDto)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Exercise with id %s not found", id)));
    }

    @Override
    @Transactional
    public ExerciseFullDto createExercise(ExerciseCreateDto dto) {
        log.info("Creating exercise with name: {}", dto.name());
        validateUniqueName(dto.name());
        Exercise exercise = exerciseMapper.toEntity(dto);
        updateEquipmentLinks(exercise, dto.equipmentIds());

        checkDefaultParametersConsistency(exercise);

        Exercise saved = exerciseRepository.save(exercise);
        log.info("Successfully created exercise with id: {}", saved.getId());
        return exerciseMapper.toFullDto(saved);
    }

    @Override
    @Transactional
    public void deleteExerciseById(Long id) {
        log.info("Deleting exercise with id: {}", id);
        if (!exerciseRepository.existsById(id)) {
            throw new EntityNotFoundException(String.format("Exercise with id %s not found", id));
        }
        exerciseRepository.deleteById(id);
        log.info("Successfully deleted exercise with id: {}", id);
    }

    @Override
    @Transactional
    public ExerciseFullDto updateExercise(Long id, ExerciseUpdateDto dto) {
        log.info("Updating exercise with id: {}", id);
        Exercise exercise = exerciseRepository.findWithFullDetailsById(id)
                .orElseThrow(() -> new EntityNotFoundException("Exercise not found with id: " + id));

        if (dto.name() != null && !dto.name().equals(exercise.getName())) {
            validateUniqueName(dto.name());
        }
        exerciseMapper.partialUpdate(dto, exercise);
        updateEquipmentLinks(exercise, dto.equipmentIds());

        checkDefaultParametersConsistency(exercise);

        Exercise saved = exerciseRepository.save(exercise);
        log.info("Successfully updated exercise with id: {}", id);
        return exerciseMapper.toFullDto(saved);
    }

    private Specification<Exercise> buildSpecification(ExerciseFilter filter) {
        log.debug("Building dynamic specification for filter: {}", filter);
        return Stream.of(
                        ExerciseSpecifications.hasExerciseType(filter.type()),
                        ExerciseSpecifications.hasDifficultyLevel(filter.difficulty()),
                        ExerciseSpecifications.nameLike(filter.name()),
                        ExerciseSpecifications.hasAnyMuscleGroup(filter.muscleGroups())
                )
                .filter(Objects::nonNull)
                .reduce(Specification.unrestricted(), Specification::and);
    }

    private void updateEquipmentLinks(Exercise exercise, Set<Long> equipmentIds) {
        if (equipmentIds != null) {
            if (equipmentIds.isEmpty()) {
                exercise.getEquipment().clear();
                return;
            }
            log.debug("Linking equipment IDs {} to exercise", equipmentIds);
            List<Equipment> equipments = equipmentRepository.findAllById(equipmentIds);
            ValidationUtils.verifyAllIdsFound(equipments, equipmentIds, "equipment");
            exercise.setEquipment(new HashSet<>(equipments));
        }
    }

    private void validateUniqueName(String name) {
        if (exerciseRepository.existsByName(name)) {
            throw new AlreadyExistsException(String.format("Exercise with name %s already exists", name));
        }
    }

    private void checkDefaultParametersConsistency(Exercise exercise) {
        exercise.getMeasurementType().validateKeysAndValues(exercise.getDetails().getDefaultParameters());
    }


}
