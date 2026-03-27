package com.github.ivanbakurevich.progressive.unit.service;

import com.github.ivanbakurevich.progressive.annotation.Unit;
import com.github.ivanbakurevich.progressive.dto.ExerciseFullDto;
import com.github.ivanbakurevich.progressive.entity.Exercise;
import com.github.ivanbakurevich.progressive.entity.Instruction;
import com.github.ivanbakurevich.progressive.entity.Tip;
import com.github.ivanbakurevich.progressive.exception.EntityNotFoundException;
import com.github.ivanbakurevich.progressive.mapper.EquipmentMapper;
import com.github.ivanbakurevich.progressive.mapper.ExerciseMapper;
import com.github.ivanbakurevich.progressive.mapper.ExerciseMapperImpl;
import com.github.ivanbakurevich.progressive.repository.ExerciseRepository;
import com.github.ivanbakurevich.progressive.service.impl.ExerciseServiceImpl;
import org.instancio.Instancio;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@Unit
@DisplayName("Unit: ExerciseService test")
@ExtendWith(MockitoExtension.class)
class ExerciseServiceTest {

    @Mock
    private ExerciseRepository exerciseRepository;

    private EquipmentMapper equipmentMapper = Mappers.getMapper(EquipmentMapper.class);

    @Spy
    private ExerciseMapper exerciseMapper = new ExerciseMapperImpl(equipmentMapper);

    @InjectMocks
    private ExerciseServiceImpl exerciseService;

    @Test
    void getExerciseWithDetailsById_WhenNotExists_ThrowsException() {
        Long id = 1L;
        when(exerciseRepository.findWithFullDetailsById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> exerciseService.getExerciseWithDetailsById(id))
                .isInstanceOf(EntityNotFoundException.class);
        verify(exerciseRepository).findWithFullDetailsById(id);
        verifyNoMoreInteractions(exerciseRepository);
        verifyNoInteractions(exerciseMapper);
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
        assertThat(resultDetails.instructions()) // List<String>
                .containsExactlyInAnyOrderElementsOf(
                        exerciseDetails.getInstructions().stream()
                                .map(Instruction::getContent)
                                .toList()
                );
        assertThat(resultDetails.tips()) // List<String>
                .containsExactlyInAnyOrderElementsOf(
                        exerciseDetails.getTips().stream()
                                .map(Tip::getContent)
                                .toList()
                );

        verify(exerciseRepository).findWithFullDetailsById(id);
        verifyNoMoreInteractions(exerciseRepository);
        verify(exerciseMapper).toFullDto(exercise);
    }
}
