package com.github.ivanbakurevich.progressive.core.controller.impl;

import com.github.ivanbakurevich.progressive.core.controller.EquipmentController;
import com.github.ivanbakurevich.progressive.core.dto.EquipmentCreateDto;
import com.github.ivanbakurevich.progressive.core.dto.EquipmentDto;
import com.github.ivanbakurevich.progressive.core.dto.EquipmentUpdateDto;
import com.github.ivanbakurevich.progressive.core.service.EquipmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("api/v1/equipments")
@RequiredArgsConstructor
@Slf4j
public class EquipmentControllerImpl implements EquipmentController {

    private final EquipmentService equipmentService;

    @Override
    public List<EquipmentDto> getAllEquipments() {
        log.info("REST request to get all Equipments");
        return equipmentService.getAllEquipments();
    }

    @Override
    public EquipmentDto getEquipmentById(Long id) {
        log.info("REST request to get Equipment by ID: {}", id);
        return equipmentService.getEquipmentById(id);
    }

    @Override
    public EquipmentDto createEquipment(@Valid EquipmentCreateDto equipmentCreateDto) {
        log.info("REST request to create Equipment: {}", equipmentCreateDto.name());
        return equipmentService.createEquipment(equipmentCreateDto);
    }

    @Override
    public EquipmentDto updateEquipment(Long id, @Valid EquipmentUpdateDto equipmentUpdateDto) {
        log.info("REST request to update Equipment ID: {}", id);
        return equipmentService.updateEquipment(id, equipmentUpdateDto);
    }

    @Override
    public void deleteEquipmentById(Long id) {
        log.info("REST request to delete Equipment ID: {}", id);
        equipmentService.deleteEquipmentById(id);
    }
}
