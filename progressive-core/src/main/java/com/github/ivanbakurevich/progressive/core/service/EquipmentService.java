package com.github.ivanbakurevich.progressive.core.service;

import com.github.ivanbakurevich.progressive.core.dto.EquipmentCreateDto;
import com.github.ivanbakurevich.progressive.core.dto.EquipmentDto;
import com.github.ivanbakurevich.progressive.core.dto.EquipmentUpdateDto;

import java.util.List;

public interface EquipmentService {
    List<EquipmentDto> getAllEquipments();

    EquipmentDto getEquipmentById(Long id);

    EquipmentDto createEquipment(EquipmentCreateDto equipmentCreateDto);

    EquipmentDto updateEquipment(Long id, EquipmentUpdateDto equipmentUpdateDto);

    void deleteEquipmentById(Long id);
}
