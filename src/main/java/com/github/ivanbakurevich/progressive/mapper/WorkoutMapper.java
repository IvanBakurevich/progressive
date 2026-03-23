package com.github.ivanbakurevich.progressive.mapper;

import com.github.ivanbakurevich.progressive.dto.WorkoutFullDto;
import com.github.ivanbakurevich.progressive.dto.WorkoutShortDto;
import com.github.ivanbakurevich.progressive.entity.Workout;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface WorkoutMapper extends BaseMapper<Workout, WorkoutShortDto> {

    @Override
    @Mapping(target = "itemsCount", expression = "java(entity.getItems().size())")
    WorkoutShortDto toDto(Workout entity);

    WorkoutFullDto toFullDto(Workout entity);
}
