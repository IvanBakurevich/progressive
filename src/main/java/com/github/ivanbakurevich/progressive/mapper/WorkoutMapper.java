package com.github.ivanbakurevich.progressive.mapper;

import com.github.ivanbakurevich.progressive.dto.WorkoutCreateDto;
import com.github.ivanbakurevich.progressive.dto.WorkoutFullDto;
import com.github.ivanbakurevich.progressive.dto.WorkoutShortDto;
import com.github.ivanbakurevich.progressive.entity.Workout;
import com.github.ivanbakurevich.progressive.entity.WorkoutItem;
import com.github.ivanbakurevich.progressive.entity.WorkoutSet;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface WorkoutMapper extends BaseMapper<Workout, WorkoutShortDto> {

    @Override
    @Mapping(target = "itemsCount", expression = "java(entity.getItems().size())")
    WorkoutShortDto toDto(Workout entity);

    WorkoutFullDto toFullDto(Workout entity);

    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
    Workout toEntity(WorkoutCreateDto dto);


    @AfterMapping
    default void linkChildrenAndPosition(@MappingTarget Workout workout) {
        int itemPos = 1;
        for (WorkoutItem item : workout.getItems()) {
            item.setWorkout(workout);
            item.setPosition(itemPos++);

            int setPos = 1;
            if (item.getSets() != null) {
                for (WorkoutSet set : item.getSets()) {
                    set.setWorkoutItem(item);
                    set.setPosition(setPos++);
                }
            }
        }
    }

}
