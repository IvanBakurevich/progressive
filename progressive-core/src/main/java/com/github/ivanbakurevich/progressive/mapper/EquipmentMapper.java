package com.github.ivanbakurevich.progressive.mapper;

import com.github.ivanbakurevich.progressive.dto.EquipmentCreateDto;
import com.github.ivanbakurevich.progressive.dto.EquipmentDto;
import com.github.ivanbakurevich.progressive.dto.EquipmentUpdateDto;
import com.github.ivanbakurevich.progressive.entity.Equipment;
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
