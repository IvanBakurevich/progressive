package com.github.ivanbakurevich.progressive.controller;

import com.github.ivanbakurevich.progressive.dto.EquipmentCreateDto;
import com.github.ivanbakurevich.progressive.dto.EquipmentDto;
import com.github.ivanbakurevich.progressive.dto.EquipmentUpdateDto;

import java.util.List;

public interface EquipmentController {
    List<EquipmentDto> getAllEquipments();

    EquipmentDto getEquipmentById(Long id);

    EquipmentDto createEquipment(EquipmentCreateDto equipmentCreateDto);

    EquipmentDto updateEquipment(Long id, EquipmentUpdateDto equipmentUpdateDto);

    void deleteEquipmentById(Long id);
}
