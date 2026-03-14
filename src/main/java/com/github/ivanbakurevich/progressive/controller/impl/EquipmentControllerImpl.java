package com.github.ivanbakurevich.progressive.controller.impl;

import com.github.ivanbakurevich.progressive.controller.EquipmentController;
import com.github.ivanbakurevich.progressive.dto.EquipmentCreateDto;
import com.github.ivanbakurevich.progressive.dto.EquipmentDto;
import com.github.ivanbakurevich.progressive.dto.EquipmentUpdateDto;
import com.github.ivanbakurevich.progressive.service.EquipmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/equipments")
@RequiredArgsConstructor
@Slf4j
public class EquipmentControllerImpl implements EquipmentController {

    private final EquipmentService equipmentService;

    @GetMapping
    @Override
    public List<EquipmentDto> getAllEquipments() {
        return equipmentService.getAllEquipments();
    }

    @GetMapping("/{id}")
    @Override
    public EquipmentDto getEquipmentById(@PathVariable Long id) {
        return equipmentService.getEquipmentById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Override
    public EquipmentDto createEquipment(@RequestBody @Validated EquipmentCreateDto equipmentCreateDto) {
        return equipmentService.createEquipment(equipmentCreateDto);
    }

    @PatchMapping("/{id}")
    @Override
    public EquipmentDto updateEquipment(@PathVariable Long id, @RequestBody @Validated EquipmentUpdateDto equipmentUpdateDto) {
        return equipmentService.updateEquipment(id, equipmentUpdateDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Override
    public void deleteEquipmentById(@PathVariable Long id) {
        equipmentService.deleteEquipmentById(id);

    }
}
