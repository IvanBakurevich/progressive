package com.github.ivanbakurevich.progressive.mapper;

import com.github.ivanbakurevich.progressive.dto.*;
import com.github.ivanbakurevich.progressive.entity.Exercise;
import com.github.ivanbakurevich.progressive.entity.ExerciseDetails;
import com.github.ivanbakurevich.progressive.entity.Instruction;
import com.github.ivanbakurevich.progressive.entity.Tip;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ExerciseMapper extends BaseMapper<Exercise, ExerciseShortDto> {

    @Mapping(target = "trainingPhases", source = "allowedPhases")
    ExerciseFullDto toFullDto(Exercise entity);

    ExerciseDetailsDto toDetailsDto(ExerciseDetails entity);

    default String map(Instruction instruction) {
        return instruction == null ? null : instruction.getContent();
    }

    default String map(Tip tip) {
        return tip == null ? null : tip.getContent();
    }

    Exercise toEntity(ExerciseCreateDto exerciseCreateDto);

    ExerciseDetails toDetailsEntity(ExerciseDetailsCreateDto dto);

    default Set<Instruction> mapInstructions(List<String> strings) {
        if (strings == null || strings.isEmpty()) {
            return new LinkedHashSet<>();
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

    default Set<Tip> mapTips(List<String> strings) {
        if (strings == null || strings.isEmpty()) {
            return new LinkedHashSet<>();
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
