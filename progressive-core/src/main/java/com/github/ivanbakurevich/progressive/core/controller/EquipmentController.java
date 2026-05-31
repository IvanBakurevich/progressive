package com.github.ivanbakurevich.progressive.core.controller;

import com.github.ivanbakurevich.progressive.core.dto.EquipmentCreateDto;
import com.github.ivanbakurevich.progressive.core.dto.EquipmentDto;
import com.github.ivanbakurevich.progressive.core.dto.EquipmentUpdateDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Equipments", description = "Управление каталогом оборудования")
@RequestMapping("api/v1/equipments")
@PreAuthorize("isAuthenticated() and @auth.isAnyRole(#root)")
public interface EquipmentController {

    @Operation(summary = "Получить список всего оборудования")
    @GetMapping
    List<EquipmentDto> getAllEquipments();

    @Operation(summary = "Получить оборудование по ID")
    @ApiResponse(responseCode = "200", description = "Оборудование найдено")
    @ApiResponse(responseCode = "404", description = "Оборудование не найдено")
    @GetMapping("/{id}")
    EquipmentDto getEquipmentById(@Parameter(description = "ID оборудования") @PathVariable Long id);

    @Operation(summary = "Создать новое оборудование")
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    EquipmentDto createEquipment(@RequestBody EquipmentCreateDto equipmentCreateDto);

    @Operation(summary = "Частично обновить оборудование", description = "Обновляет только переданные поля")
    @PatchMapping("/{id}")
    EquipmentDto updateEquipment(
            @Parameter(description = "ID оборудования") @PathVariable Long id,
            @RequestBody EquipmentUpdateDto equipmentUpdateDto
    );

    @Operation(summary = "Удалить оборудование")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    void deleteEquipmentById(@Parameter(description = "ID оборудования") @PathVariable Long id);
}
