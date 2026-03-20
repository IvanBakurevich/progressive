package com.github.ivanbakurevich.progressive.mapper;

import com.github.ivanbakurevich.progressive.dto.ExerciseShortDto;
import com.github.ivanbakurevich.progressive.entity.Exercise;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ExerciseMapper extends BaseMapper<Exercise, ExerciseShortDto> {
}
