package com.github.ivanbakurevich.progressive.controller.impl;

import com.github.ivanbakurevich.progressive.controller.EquipmentController;
import com.github.ivanbakurevich.progressive.dto.EquipmentCreateDto;
import com.github.ivanbakurevich.progressive.dto.EquipmentDto;
import com.github.ivanbakurevich.progressive.dto.EquipmentUpdateDto;
import com.github.ivanbakurevich.progressive.service.EquipmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/equipments")
@RequiredArgsConstructor
@Slf4j
public class EquipmentControllerImpl implements EquipmentController {

    private final EquipmentService equipmentService;

    @Override
    public List<EquipmentDto> getAllEquipments() {
        log.info("REST request to get all Equipments"); // Короткая фиксация факта
        return equipmentService.getAllEquipments();
    }

    @Override
    public EquipmentDto getEquipmentById(Long id) {
        log.info("REST request to get Equipment by ID: {}", id);
        return equipmentService.getEquipmentById(id);
    }

    @Override
    @ResponseStatus(HttpStatus.CREATED)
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
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEquipmentById(Long id) {
        log.info("REST request to delete Equipment ID: {}", id);
        equipmentService.deleteEquipmentById(id);
    }
}
