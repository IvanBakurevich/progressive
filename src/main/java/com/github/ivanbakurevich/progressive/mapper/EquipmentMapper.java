package com.github.ivanbakurevich.progressive.mapper;

import com.github.ivanbakurevich.progressive.dto.EquipmentCreateDto;
import com.github.ivanbakurevich.progressive.dto.EquipmentDto;
import com.github.ivanbakurevich.progressive.dto.EquipmentUpdateDto;
import com.github.ivanbakurevich.progressive.entity.Equipment;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface EquipmentMapper extends BaseMapper<Equipment, EquipmentDto> {

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Equipment partialUpdate(EquipmentUpdateDto dto, @MappingTarget Equipment entity);

    Equipment toEntity(EquipmentCreateDto dto);
}
