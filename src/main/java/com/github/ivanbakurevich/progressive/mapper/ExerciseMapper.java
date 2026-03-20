package com.github.ivanbakurevich.progressive.mapper;

import com.github.ivanbakurevich.progressive.dto.ExerciseDetailsDto;
import com.github.ivanbakurevich.progressive.dto.ExerciseFullDto;
import com.github.ivanbakurevich.progressive.dto.ExerciseShortDto;
import com.github.ivanbakurevich.progressive.entity.Exercise;
import com.github.ivanbakurevich.progressive.entity.ExerciseDetails;
import com.github.ivanbakurevich.progressive.entity.Instruction;
import com.github.ivanbakurevich.progressive.entity.Tip;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ExerciseMapper extends BaseMapper<Exercise, ExerciseShortDto> {

    ExerciseFullDto toFullDto(Exercise entity);

    ExerciseDetailsDto toDetailsDto(ExerciseDetails entity);

    default String map(Instruction instruction) {
        return instruction == null ? null : instruction.getContent();
    }

    default String map(Tip tip){
        return tip == null ? null : tip.getContent();
    }
}
