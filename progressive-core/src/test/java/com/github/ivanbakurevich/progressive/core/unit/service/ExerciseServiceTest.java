package com.github.ivanbakurevich.progressive.core.unit.service;

import com.github.ivanbakurevich.progressive.core.annotation.Unit;
import com.github.ivanbakurevich.progressive.core.dto.*;
import com.github.ivanbakurevich.progressive.core.entity.*;
import com.github.ivanbakurevich.progressive.dto.*;
import com.github.ivanbakurevich.progressive.entity.*;
import com.github.ivanbakurevich.progressive.core.enums.DifficultyLevel;
import com.github.ivanbakurevich.progressive.core.enums.ExerciseType;
import com.github.ivanbakurevich.progressive.core.enums.MeasurementType;
import com.github.ivanbakurevich.progressive.core.enums.ParameterKey;
import com.github.ivanbakurevich.progressive.core.exception.AlreadyExistsException;
import com.github.ivanbakurevich.progressive.core.exception.BusinessValidationException;
import com.github.ivanbakurevich.progressive.core.exception.EntityNotFoundException;
import com.github.ivanbakurevich.progressive.core.mapper.EquipmentMapper;
import com.github.ivanbakurevich.progressive.core.mapper.ExerciseMapper;
import com.github.ivanbakurevich.progressive.core.mapper.ExerciseMapperImpl;
import com.github.ivanbakurevich.progressive.core.repository.ExerciseRepository;
import com.github.ivanbakurevich.progressive.core.service.EquipmentServiceInternal;
import com.github.ivanbakurevich.progressive.core.service.impl.ExerciseServiceImpl;
import com.github.ivanbakurevich.progressive.core.util.mockito.MockitoAnswers;
import org.instancio.Instancio;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.instancio.Select.field;
import static org.mockito.Mockito.*;


@Unit
@DisplayName("Unit: ExerciseService test")
@ExtendWith(MockitoExtension.class)
class ExerciseServiceTest {

    @Mock
    private ExerciseRepository exerciseRepository;

    private final EquipmentMapper equipmentMapper = Mappers.getMapper(EquipmentMapper.class);

    @Spy
    private ExerciseMapper exerciseMapper = new ExerciseMapperImpl(equipmentMapper);

    @Mock
    private EquipmentServiceInternal equipmentServiceInternal;

    @InjectMocks
    private ExerciseServiceImpl exerciseService;

    @Test
    void getAllExercisesPageable_WhenDataExists_ReturnMappedPage() {
        int totalElements = 3;
        Pageable pageable = PageRequest.of(0, 10);
        List<Exercise> exercises = Instancio.ofList(Exercise.class).size(totalElements).create();
        Page<Exercise> exercisePage = new PageImpl<>(exercises, pageable, exercises.size());
        when(exerciseRepository.findAll(ArgumentMatchers.<Specification<Exercise>>any(), eq(pageable))).thenReturn(exercisePage);

        Page<ExerciseShortDto> result = exerciseService.getAllExercisesPageable(pageable, null);

        assertThat(result)
                .isNotNull()
                .hasSize(totalElements);
        assertThat(result.getNumber()).isZero();
        assertThat(result.getTotalElements()).isEqualTo(totalElements);
        assertThat(result.getTotalPages()).isEqualTo(1);

        assertThat(result.getContent()).zipSatisfy(exercises, (dto, entity) -> {
            assertThat(dto.id()).isEqualTo(entity.getId());
            assertThat(dto.name()).isEqualTo(entity.getName());
            assertThat(dto.type()).isEqualTo(entity.getType());
            assertThat(dto.difficulty()).isEqualTo(entity.getDifficulty());
            assertThat(dto.measurementType()).isEqualTo(entity.getMeasurementType());
            assertThat(dto.muscleGroups()).containsExactlyInAnyOrderElementsOf(entity.getMuscleGroups());
        });

        verify(exerciseMapper, times(totalElements)).toDto(any(Exercise.class));
        verify(exerciseRepository).findAll(ArgumentMatchers.<Specification<Exercise>>any(), eq(pageable));
    }

    @Test
    void getAllExercisesPageable_WhenNoDataFound_ReturnEmptyPage() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Exercise> exercisePage = new PageImpl<>(Collections.emptyList(), pageable, 0);
        when(exerciseRepository.findAll(ArgumentMatchers.<Specification<Exercise>>any(), eq(pageable))).thenReturn(exercisePage);

        Page<ExerciseShortDto> result = exerciseService.getAllExercisesPageable(pageable, null);

        assertThat(result)
                .isNotNull()
                .isEmpty();
        assertThat(result.getTotalElements()).isZero();
        verify(exerciseRepository).findAll(ArgumentMatchers.<Specification<Exercise>>any(), eq(pageable));
        verifyNoInteractions(exerciseMapper);
    }

    @Test
    void getAllExercisesPageable_WhenFilterProvided_PassSpecification() {
        Pageable pageable = PageRequest.of(0, 10);
        ExerciseFilter filter = Instancio.create(ExerciseFilter.class);

        when(exerciseRepository.findAll(ArgumentMatchers.<Specification<Exercise>>any(), eq(pageable)))
                .thenReturn(Page.empty());

        exerciseService.getAllExercisesPageable(pageable, filter);

        verify(exerciseRepository).findAll(ArgumentMatchers.<Specification<Exercise>>any(), eq(pageable));

    }

    @Test
    void getExerciseWithDetailsById_WhenNotExists_ThrowsException() {
        Long id = 1L;
        when(exerciseRepository.findWithFullDetailsById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> exerciseService.getExerciseWithDetailsById(id))
                .isInstanceOf(EntityNotFoundException.class);
        verify(exerciseRepository).findWithFullDetailsById(id);
        verifyNoMoreInteractions(exerciseRepository);
    }

    @Test
    void getExerciseWithDetailsById_WhenExists_ReturnsExercise() {
        Long id = 1L;
        Exercise exercise = Instancio.create(Exercise.class);
        exercise.setId(id);
        when(exerciseRepository.findWithFullDetailsById(id)).thenReturn(Optional.of(exercise));

        var result = exerciseService.getExerciseWithDetailsById(id);
        assertThat(result).isNotNull();
        assertThat(result)
                .usingRecursiveComparison()
                .ignoringFields(
                        ExerciseFullDto.Fields.muscleGroups,
                        ExerciseFullDto.Fields.trainingPhases,
                        ExerciseFullDto.Fields.equipment,
                        ExerciseFullDto.Fields.details
                )
                .isEqualTo(exercise);
        assertThat(result.muscleGroups()).containsExactlyInAnyOrderElementsOf(exercise.getMuscleGroups());
        assertThat(result.trainingPhases()).containsExactlyInAnyOrderElementsOf(exercise.getAllowedPhases());
        assertThat(result.equipment())
                .usingRecursiveComparison()
                .ignoringCollectionOrder()
                .isEqualTo(exercise.getEquipment());

        var resultDetails = result.details();
        var exerciseDetails = exercise.getDetails();

        assertThat(resultDetails)
                .usingRecursiveComparison()
                .ignoringFields(
                        ExerciseFullDto.ExerciseDetailsDto.Fields.instructions,
                        ExerciseFullDto.ExerciseDetailsDto.Fields.tips,
                        ExerciseFullDto.ExerciseDetailsDto.Fields.defaultParameters
                )
                .isEqualTo(exerciseDetails);
        assertThat(resultDetails.defaultParameters()).containsAllEntriesOf(exerciseDetails.getDefaultParameters());
        assertThat(resultDetails.instructions())
                .containsExactlyInAnyOrderElementsOf(
                        exerciseDetails.getInstructions().stream()
                                .map(Instruction::getContent)
                                .toList()
                );
        assertThat(resultDetails.tips())
                .containsExactlyInAnyOrderElementsOf(
                        exerciseDetails.getTips().stream()
                                .map(Tip::getContent)
                                .toList()
                );

        verify(exerciseRepository).findWithFullDetailsById(id);
        verifyNoMoreInteractions(exerciseRepository);
        verify(exerciseMapper).toFullDto(exercise);
    }

    @Test
    void createExercise_WhenNameTakenByAnotherExercise_ThrowsException() {
        ExerciseCreateDto dto = Instancio.create(ExerciseCreateDto.class);
        when(exerciseRepository.existsByName(dto.name())).thenReturn(true);

        assertThatThrownBy(() -> exerciseService.createExercise(dto))
                .isInstanceOf(AlreadyExistsException.class);
        verify(exerciseRepository).existsByName(dto.name());
        verify(exerciseRepository, never()).save(any(Exercise.class));
        verifyNoMoreInteractions(exerciseRepository);
    }

    @Test
    void createExercise_WhenNonExistentEquipmentIds_ThrowsException() {
        ExerciseCreateDto dto = Instancio.create(ExerciseCreateDto.class);
        when(exerciseRepository.existsByName(dto.name())).thenReturn(false);
        when(equipmentServiceInternal.requireEquipmentsByIds(dto.equipmentIds()))
                .thenThrow(new EntityNotFoundException("Some equipment not found"));

        assertThatThrownBy(() -> exerciseService.createExercise(dto))
                .isInstanceOf(EntityNotFoundException.class);

        verify(exerciseRepository).existsByName(dto.name());
        verify(exerciseRepository, never()).save(any(Exercise.class));
        verifyNoMoreInteractions(exerciseRepository);
    }

    @Test
    void createExercise_WhenNonConsistentDefaultParameters_ThrowsException() {
        ExerciseCreateDto dto = Instancio.of(ExerciseCreateDto.class)
                .set(field(ExerciseCreateDto.ExerciseDetailsCreateDto::defaultParameters),
                        Map.of(ParameterKey.REPS, -5))
                .create();
        when(exerciseRepository.existsByName(dto.name())).thenReturn(false);
        when(equipmentServiceInternal.requireEquipmentsByIds(dto.equipmentIds())).thenReturn(Collections.emptyList());

        assertThatThrownBy(() -> exerciseService.createExercise(dto))
                .isInstanceOf(BusinessValidationException.class);

        verify(exerciseRepository).existsByName(dto.name());
        verify(exerciseRepository, never()).save(any(Exercise.class));
        verifyNoMoreInteractions(exerciseRepository);
    }

    @Test
    void createExercise_CreateExerciseWithMinimumFields_ReturnsExercise() {
        ExerciseCreateDto dto = ExerciseCreateDto.builder()
                .name("exercise1")
                .type(ExerciseType.BODYWEIGHT)
                .difficulty(DifficultyLevel.ADVANCED)
                .measurementType(MeasurementType.REPS)
                .build();

        when(exerciseRepository.existsByName(dto.name())).thenReturn(false);
        when(exerciseRepository.save(any(Exercise.class))).thenAnswer(MockitoAnswers.returnWithId());

        ExerciseFullDto result = exerciseService.createExercise(dto);
        assertThat(result).isNotNull();
        assertThat(result.id()).isNotNull();
        assertThat(result.name()).isEqualTo(dto.name());
        assertThat(result.type()).isEqualTo(dto.type());
        assertThat(result.difficulty()).isEqualTo(dto.difficulty());
        assertThat(result.measurementType()).isEqualTo(dto.measurementType());
        assertThat(result.muscleGroups()).isEmpty();
        assertThat(result.trainingPhases()).isEmpty();
        assertThat(result.equipment()).isEmpty();
        var resultDetails = result.details();
        var emptyDetails = new ExerciseDetails();
        assertThat(resultDetails).isNotNull();
        assertThat(resultDetails)
                .usingRecursiveComparison()
                .isEqualTo(emptyDetails);
        verify(exerciseRepository).existsByName(dto.name());
        verify(exerciseRepository).save(any(Exercise.class));
        verifyNoMoreInteractions(exerciseRepository);
        verifyNoInteractions(equipmentServiceInternal);
    }

    @Test
    void createExercise_CreateExerciseWithAllFields_ReturnsExercise() {
        ExerciseCreateDto dto = Instancio.of(ExerciseCreateDto.class)
                .generate(field(ExerciseCreateDto::equipmentIds), gen -> gen.collection().size(3))
                .set(field(ExerciseCreateDto::measurementType), MeasurementType.REPS)
                .set(field(ExerciseCreateDto.ExerciseDetailsCreateDto::defaultParameters),
                        Map.of(ParameterKey.REPS, 30))
                .create();
        Set<Long> ids = dto.equipmentIds();
        var idIterator = ids.iterator();
        List<Equipment> equipments = Instancio.ofList(Equipment.class)
                .size(ids.size())
                .supply(field(Equipment::getId), idIterator::next)
                .create();
        when(exerciseRepository.existsByName(dto.name())).thenReturn(false);
        when(equipmentServiceInternal.requireEquipmentsByIds(dto.equipmentIds())).thenReturn(equipments);
        when(exerciseRepository.save(any(Exercise.class))).thenAnswer(MockitoAnswers.returnWithId());

        ExerciseFullDto result = exerciseService.createExercise(dto);
        assertThat(result).isNotNull();
        assertThat(result.id()).isNotNull();
        assertThat(result.name()).isEqualTo(dto.name());
        assertThat(result.type()).isEqualTo(dto.type());
        assertThat(result.difficulty()).isEqualTo(dto.difficulty());
        assertThat(result.measurementType()).isEqualTo(dto.measurementType());
        assertThat(result.muscleGroups()).containsExactlyInAnyOrderElementsOf(dto.muscleGroups());
        assertThat(result.trainingPhases()).containsExactlyInAnyOrderElementsOf(dto.allowedPhases());
        assertThat(result.equipment())
                .usingRecursiveComparison()
                .ignoringCollectionOrder()
                .isEqualTo(equipments);
        var resultDetails = result.details();
        var dtoDetails = dto.details();
        assertThat(resultDetails).isNotNull();
        assertThat(resultDetails.description()).isEqualTo(dtoDetails.description());
        assertThat(resultDetails.imageUrl()).isEqualTo(dtoDetails.imageUrl());
        assertThat(resultDetails.videoUrl()).isEqualTo(dtoDetails.videoUrl());
        assertThat(resultDetails.tips()).containsExactlyInAnyOrderElementsOf(dtoDetails.tips());
        assertThat(resultDetails.instructions()).containsExactlyInAnyOrderElementsOf(dtoDetails.instructions());
        assertThat(resultDetails.defaultParameters()).containsAllEntriesOf(dtoDetails.defaultParameters());
        verify(exerciseRepository).existsByName(dto.name());
        verify(exerciseRepository).save(any(Exercise.class));
        verifyNoMoreInteractions(exerciseRepository);
        verify(equipmentServiceInternal).requireEquipmentsByIds(dto.equipmentIds());
    }

    @Test
    void updateExercise_WhenIdNotExists_ThrowsException() {
        Long id = 1L;
        ExerciseUpdateDto dto = Instancio.create(ExerciseUpdateDto.class);
        when(exerciseRepository.findWithFullDetailsById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> exerciseService.updateExercise(id, dto))
                .isInstanceOf(EntityNotFoundException.class);
        verify(exerciseRepository).findWithFullDetailsById(id);
        verify(exerciseRepository, never()).save(any(Exercise.class));
        verifyNoMoreInteractions(exerciseRepository);
    }

    @Test
    void updateExercise_WhenNameTakenByAnotherExercise_ThrowsException() {
        Long id = 1L;
        ExerciseUpdateDto dto = Instancio.create(ExerciseUpdateDto.class);
        Exercise exercise = Instancio.create(Exercise.class);
        exercise.setId(id);
        when(exerciseRepository.findWithFullDetailsById(id)).thenReturn(Optional.of(exercise));
        when(exerciseRepository.existsByName(dto.name())).thenReturn(true);

        assertThatThrownBy(() -> exerciseService.updateExercise(id, dto))
                .isInstanceOf(AlreadyExistsException.class);
        verify(exerciseRepository).existsByName(dto.name());
        verify(exerciseRepository).findWithFullDetailsById(id);
        verify(exerciseRepository, never()).save(any(Exercise.class));
        verifyNoMoreInteractions(exerciseRepository);
    }

    @Test
    void updateExercise_WhenNonExistentEquipmentIds_ThrowsException() {
        Long id = 1L;
        ExerciseUpdateDto dto = Instancio.create(ExerciseUpdateDto.class);
        Exercise exercise = Instancio.create(Exercise.class);
        exercise.setId(id);
        when(exerciseRepository.findWithFullDetailsById(id)).thenReturn(Optional.of(exercise));
        when(exerciseRepository.existsByName(dto.name())).thenReturn(false);

        when(equipmentServiceInternal.requireEquipmentsByIds(dto.equipmentIds()))
                .thenThrow(new EntityNotFoundException("Some equipment not found"));

        assertThatThrownBy(() -> exerciseService.updateExercise(id, dto))
                .isInstanceOf(EntityNotFoundException.class);
        verify(exerciseRepository).existsByName(dto.name());
        verify(exerciseRepository).findWithFullDetailsById(id);
        verify(exerciseRepository, never()).save(any(Exercise.class));
        verifyNoMoreInteractions(exerciseRepository);
    }

    @Test
    void updateExercise_WhenNonConsistentDefaultParameters_ThrowsException() {
        Long id = 1L;
        ExerciseUpdateDto dto = Instancio.of(ExerciseUpdateDto.class)
                .set(field(ExerciseUpdateDto.ExerciseDetailsUpdateDto::defaultParameters),
                        Map.of(ParameterKey.REPS, -5))
                .create();
        Exercise exercise = Instancio.create(Exercise.class);
        exercise.setId(id);
        when(exerciseRepository.findWithFullDetailsById(id)).thenReturn(Optional.of(exercise));
        when(exerciseRepository.existsByName(dto.name())).thenReturn(false);
        when(equipmentServiceInternal.requireEquipmentsByIds(dto.equipmentIds())).thenReturn(Collections.emptyList());

        assertThatThrownBy(() -> exerciseService.updateExercise(id, dto))
                .isInstanceOf(BusinessValidationException.class);

        verify(exerciseRepository).findWithFullDetailsById(id);
        verify(exerciseRepository).existsByName(dto.name());
        verify(exerciseRepository, never()).save(any(Exercise.class));
        verifyNoMoreInteractions(exerciseRepository);
    }

    @Test
    void updateExercise_UpdateExerciseSomeFields_ReturnsExercisePartiallyUpdated() {
        Long id = 1L;
        ExerciseUpdateDto dto = ExerciseUpdateDto.builder()
                .name("exercise1")
                .equipmentIds(Collections.emptySet())
                .build();
        Exercise originalExersice = Instancio.of(Exercise.class)
                .set(field(Exercise::getMeasurementType), MeasurementType.REPS)
                .set(field(ExerciseDetails::getDefaultParameters),
                        Map.of(ParameterKey.REPS, 30))
                .create();
        originalExersice.setId(id);
        when(exerciseRepository.findWithFullDetailsById(id)).thenReturn(Optional.of(originalExersice));
        when(exerciseRepository.existsByName(dto.name())).thenReturn(false);
        when(exerciseRepository.save(any(Exercise.class))).thenAnswer(MockitoAnswers.identity());

        ExerciseFullDto result = exerciseService.updateExercise(id, dto);

        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo(dto.name());
        assertThat(result.measurementType()).isEqualTo(originalExersice.getMeasurementType());
        assertThat(result.difficulty()).isEqualTo(originalExersice.getDifficulty());
        assertThat(result.type()).isEqualTo(originalExersice.getType());
        assertThat(result.muscleGroups()).containsExactlyInAnyOrderElementsOf(originalExersice.getMuscleGroups());
        assertThat(result.equipment()).isEmpty();

        var resultDetails = result.details();
        var originalDetails = originalExersice.getDetails();

        assertThat(resultDetails).isNotNull();
        assertThat(resultDetails.description()).isEqualTo(originalDetails.getDescription());
        assertThat(resultDetails.imageUrl()).isEqualTo(originalDetails.getImageUrl());
        assertThat(resultDetails.videoUrl()).isEqualTo(originalDetails.getVideoUrl());
        assertThat(resultDetails.tips()).containsExactlyInAnyOrderElementsOf(
                originalDetails.getTips().stream()
                        .map(Tip::getContent)
                        .toList()
        );
        assertThat(resultDetails.instructions()).containsExactlyInAnyOrderElementsOf(
                originalDetails.getInstructions().stream()
                        .map(Instruction::getContent)
                        .toList()
        );
        assertThat(resultDetails.defaultParameters()).containsAllEntriesOf(originalDetails.getDefaultParameters());

        verify(exerciseRepository).findWithFullDetailsById(id);
        verify(exerciseRepository).existsByName(dto.name());
        verify(exerciseRepository).save(any(Exercise.class));
        verifyNoMoreInteractions(exerciseRepository);
        verifyNoInteractions(equipmentServiceInternal);
    }

    @Test
    void updateExercise_UpdateExerciseWithAllFields_ReturnsExercise() {
        Long id = 1L;
        ExerciseUpdateDto dto = Instancio.of(ExerciseUpdateDto.class)
                .generate(field(ExerciseUpdateDto::equipmentIds), gen -> gen.collection().size(3))
                .set(field(ExerciseUpdateDto::measurementType), MeasurementType.REPS)
                .set(field(ExerciseUpdateDto.ExerciseDetailsUpdateDto::defaultParameters),
                        Map.of(ParameterKey.REPS, 30))
                .create();
        Set<Long> ids = dto.equipmentIds();
        var idIterator = ids.iterator();
        List<Equipment> equipments = Instancio.ofList(Equipment.class)
                .size(ids.size())
                .supply(field(Equipment::getId), idIterator::next)
                .create();
        Exercise originalExersice = Instancio.create(Exercise.class);
        originalExersice.setId(id);
        when(exerciseRepository.findWithFullDetailsById(id)).thenReturn(Optional.of(originalExersice));
        when(exerciseRepository.existsByName(dto.name())).thenReturn(false);
        when(equipmentServiceInternal.requireEquipmentsByIds(dto.equipmentIds())).thenReturn(equipments);
        when(exerciseRepository.save(any(Exercise.class))).thenAnswer(MockitoAnswers.identity());

        ExerciseFullDto result = exerciseService.updateExercise(id, dto);

        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(id);
        assertThat(result.name()).isEqualTo(dto.name());
        assertThat(result.type()).isEqualTo(dto.type());
        assertThat(result.measurementType()).isEqualTo(dto.measurementType());
        assertThat(result.difficulty()).isEqualTo(dto.difficulty());
        assertThat(result.muscleGroups()).containsExactlyInAnyOrderElementsOf(dto.muscleGroups());
        assertThat(result.trainingPhases()).containsExactlyInAnyOrderElementsOf(dto.allowedPhases());
        assertThat(result.equipment())
                .usingRecursiveComparison()
                .ignoringCollectionOrder()
                .isEqualTo(equipments);
        var resultDetails = result.details();
        var dtoDetails = dto.details();
        assertThat(resultDetails).isNotNull();
        assertThat(resultDetails.description()).isEqualTo(dtoDetails.description());
        assertThat(resultDetails.imageUrl()).isEqualTo(dtoDetails.imageUrl());
        assertThat(resultDetails.videoUrl()).isEqualTo(dtoDetails.videoUrl());
        assertThat(resultDetails.tips()).containsExactlyInAnyOrderElementsOf(dtoDetails.tips());
        assertThat(resultDetails.instructions()).containsExactlyInAnyOrderElementsOf(dtoDetails.instructions());
        assertThat(resultDetails.defaultParameters()).containsAllEntriesOf(dtoDetails.defaultParameters());

        verify(exerciseRepository).findWithFullDetailsById(id);
        verify(exerciseRepository).existsByName(dto.name());
        verify(exerciseRepository).save(any(Exercise.class));
        verifyNoMoreInteractions(exerciseRepository);
        verify(equipmentServiceInternal).requireEquipmentsByIds(dto.equipmentIds());
    }

    @Test
    void deleteExerciseById_WhenNotExists_ThrowsException() {
        Long id = 1L;
        when(exerciseRepository.existsById(id)).thenReturn(false);
        assertThatThrownBy(() -> exerciseService.deleteExerciseById(id))
                .isInstanceOf(EntityNotFoundException.class);

        verify(exerciseRepository).existsById(id);
        verify(exerciseRepository, never()).deleteById(anyLong());
        verifyNoMoreInteractions(exerciseRepository);
    }

    @Test
    void deleteExerciseById_WhenExists_ReturnsExercise_Success() {
        Long id = 1L;
        when(exerciseRepository.existsById(id)).thenReturn(true);

        exerciseService.deleteExerciseById(id);

        verify(exerciseRepository).existsById(id);
        verify(exerciseRepository).deleteById(id);
        verifyNoMoreInteractions(exerciseRepository);
    }
}
