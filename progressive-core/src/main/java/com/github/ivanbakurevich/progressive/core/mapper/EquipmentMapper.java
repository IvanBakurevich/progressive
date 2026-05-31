package com.github.ivanbakurevich.progressive.core.mapper;

import com.github.ivanbakurevich.progressive.core.dto.EquipmentCreateDto;
import com.github.ivanbakurevich.progressive.core.dto.EquipmentDto;
import com.github.ivanbakurevich.progressive.core.dto.EquipmentUpdateDto;
import com.github.ivanbakurevich.progressive.core.entity.Equipment;
import org.mapstruct.InheritConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(config = BaseMapper.class)
public interface EquipmentMapper extends BaseMapper<Equipment, EquipmentDto> {

    @InheritConfiguration(name = "partialUpdate")
    Equipment partialUpdate(EquipmentUpdateDto dto, @MappingTarget Equipment entity);

    @InheritConfiguration(name = "toEntity")
    Equipment toEntity(EquipmentCreateDto dto);
}
