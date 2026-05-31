package com.github.ivanbakurevich.progressive.core.mapper;

import com.github.ivanbakurevich.progressive.core.dto.ExerciseCreateDto;
import com.github.ivanbakurevich.progressive.core.dto.ExerciseFullDto;
import com.github.ivanbakurevich.progressive.core.dto.ExerciseShortDto;
import com.github.ivanbakurevich.progressive.core.dto.ExerciseUpdateDto;
import com.github.ivanbakurevich.progressive.core.entity.Exercise;
import com.github.ivanbakurevich.progressive.core.entity.ExerciseDetails;
import com.github.ivanbakurevich.progressive.core.entity.Instruction;
import com.github.ivanbakurevich.progressive.core.entity.Tip;
import jakarta.annotation.Nullable;
import org.mapstruct.*;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(config = BaseMapper.class, uses = {EquipmentMapper.class})
public interface ExerciseMapper extends BaseMapper<Exercise, ExerciseShortDto> {

    @Mapping(target = "trainingPhases", source = "allowedPhases")
    ExerciseFullDto toFullDto(Exercise entity);

    ExerciseFullDto.ExerciseDetailsDto toDetailsDto(ExerciseDetails entity);

    default String map(Instruction instruction) {
        return instruction == null ? null : instruction.getContent();
    }

    default String map(Tip tip) {
        return tip == null ? null : tip.getContent();
    }

    @InheritConfiguration(name = "toEntity")
    Exercise toEntity(ExerciseCreateDto exerciseCreateDto);

    @InheritConfiguration(name = "toEntity")
    ExerciseDetails toDetailsEntity(ExerciseCreateDto.ExerciseDetailsCreateDto dto);

    @Mapping(target = "equipment", ignore = true)
    @Mapping(target = "allowedPhases", source = "allowedPhases")
    @InheritConfiguration(name = "partialUpdate")
    void partialUpdate(ExerciseUpdateDto dto, @MappingTarget Exercise entity);

    @Mapping(target = "exercise", ignore = true)
    @InheritConfiguration(name = "partialUpdate")
    void updateDetails(ExerciseUpdateDto.ExerciseDetailsUpdateDto dto, @MappingTarget ExerciseDetails entity);

    @AfterMapping
    default void linkDetails(@MappingTarget Exercise exercise) {
        if (exercise.getDetails() == null) {
            ExerciseDetails stub = new ExerciseDetails();
            stub.setExercise(exercise);
            exercise.setDetails(stub);
        } else {
            exercise.getDetails().setExercise(exercise);
        }
    }

    @AfterMapping
    default void linkInstructionsAndTips(@MappingTarget ExerciseDetails entity) {
        if (entity.getInstructions() != null) {
            entity.getInstructions().forEach(i -> i.setExerciseDetails(entity));
        }
        if (entity.getTips() != null) {
            entity.getTips().forEach(t -> t.setExerciseDetails(entity));
        }
    }


    @Nullable
    default Set<Instruction> mapInstructions(List<String> strings) {
        if (strings == null) {
            return null;
        }
        Set<Instruction> result = new LinkedHashSet<>();
        for (int i = 0; i < strings.size(); i++) {
            Instruction instruction = new Instruction();
            instruction.setContent(strings.get(i));
            instruction.setStepNumber(i + 1);
            result.add(instruction);
        }
        return result;
    }

    @Nullable
    default Set<Tip> mapTips(List<String> strings) {
        if (strings == null) {
            return null;
        }
        return strings.stream()
                .map(s -> {
                    Tip tip = new Tip();
                    tip.setContent(s);
                    return tip;
                })
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
