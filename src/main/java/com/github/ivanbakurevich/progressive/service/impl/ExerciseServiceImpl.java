package com.github.ivanbakurevich.progressive.service.impl;

import com.github.ivanbakurevich.progressive.dto.ExerciseCreateDto;
import com.github.ivanbakurevich.progressive.dto.ExerciseFilter;
import com.github.ivanbakurevich.progressive.dto.ExerciseFullDto;
import com.github.ivanbakurevich.progressive.dto.ExerciseShortDto;
import com.github.ivanbakurevich.progressive.entity.Equipment;
import com.github.ivanbakurevich.progressive.entity.Exercise;
import com.github.ivanbakurevich.progressive.entity.ExerciseDetails;
import com.github.ivanbakurevich.progressive.exception.AlreadyExistsException;
import com.github.ivanbakurevich.progressive.exception.EntityNotFoundException;
import com.github.ivanbakurevich.progressive.mapper.ExerciseMapper;
import com.github.ivanbakurevich.progressive.repository.EquipmentRepository;
import com.github.ivanbakurevich.progressive.repository.ExerciseRepository;
import com.github.ivanbakurevich.progressive.repository.specification.ExerciseSpecifications;
import com.github.ivanbakurevich.progressive.service.ExerciseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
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
        log.info("Creating exercise  with name: {}", dto.name());
        validateUniqueName(dto.name());
        Exercise exercise = exerciseMapper.toEntity(dto);

        if (exercise.getDetails() == null) {
            log.debug("No details provided, creating empty ExerciseDetails");
            ExerciseDetails emptyDetails = new ExerciseDetails();
            emptyDetails.setExercise(exercise);
            exercise.setDetails(emptyDetails);
        }

        if (dto.equipmentIds() != null && !dto.equipmentIds().isEmpty()) {
            List<Equipment> equipments = equipmentRepository.findAllById(dto.equipmentIds());
            exercise.setEquipment(new HashSet<>(equipments));
        }

        Exercise saved = exerciseRepository.save(exercise);
        return exerciseMapper.toFullDto(saved);
    }

    @Override
    @Transactional
    public void deleteExerciseById(Long id) {
        log.info("Deleting exercise with id: {}", id);
        if (!exerciseRepository.existsById(id)) {
            String message = String.format("Exercise with id %s not found", id);
            log.warn("Deletion failed: {}", message);
            throw new EntityNotFoundException(message);
        }
        exerciseRepository.deleteById(id);
        log.info("Successfully deleted exercise with id: {}", id);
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

    private void validateUniqueName(String name) {
        if (exerciseRepository.existsByName(name)) {
            String message = String.format("Exercise with name %s already exists", name);
            log.warn("Validation failed: {}", message);
            throw new AlreadyExistsException(message);
        }
    }


}
