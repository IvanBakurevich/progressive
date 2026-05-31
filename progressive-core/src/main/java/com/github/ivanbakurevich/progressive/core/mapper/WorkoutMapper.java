package com.github.ivanbakurevich.progressive.core.mapper;

import com.github.ivanbakurevich.progressive.core.dto.WorkoutCreateDto;
import com.github.ivanbakurevich.progressive.core.dto.WorkoutFullDto;
import com.github.ivanbakurevich.progressive.core.dto.WorkoutShortDto;
import com.github.ivanbakurevich.progressive.core.entity.Workout;
import com.github.ivanbakurevich.progressive.core.entity.WorkoutItem;
import com.github.ivanbakurevich.progressive.core.entity.WorkoutSet;
import org.mapstruct.*;

@Mapper(config = BaseMapper.class, uses = EquipmentMapper.class)
public interface WorkoutMapper extends BaseMapper<Workout, WorkoutShortDto> {

    @Override
    @Mapping(target = "itemsCount", expression = "java(entity.getItems().size())")
    WorkoutShortDto toDto(Workout entity);

    WorkoutFullDto toFullDto(Workout entity);

    //TODO task: потенциально опасная логика с игнором, мб переписать, добавить мапперы для item и set
    // логику aftermapping так же разнести по мапперам чайлдов
    @BeanMapping(unmappedTargetPolicy = ReportingPolicy.IGNORE)
//    @InheritConfiguration(name = "toEntity")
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
