package com.github.ivanbakurevich.progressive.core.service.impl;

import com.github.ivanbakurevich.progressive.core.dto.EquipmentCreateDto;
import com.github.ivanbakurevich.progressive.core.dto.EquipmentDto;
import com.github.ivanbakurevich.progressive.core.dto.EquipmentUpdateDto;
import com.github.ivanbakurevich.progressive.core.entity.Equipment;
import com.github.ivanbakurevich.progressive.core.exception.AlreadyExistsException;
import com.github.ivanbakurevich.progressive.core.exception.EntityNotFoundException;
import com.github.ivanbakurevich.progressive.core.mapper.EquipmentMapper;
import com.github.ivanbakurevich.progressive.core.repository.EquipmentRepository;
import com.github.ivanbakurevich.progressive.core.service.EquipmentService;
import com.github.ivanbakurevich.progressive.core.service.EquipmentServiceInternal;
import com.github.ivanbakurevich.progressive.core.util.ValidationUtils;
import com.github.ivanbakurevich.progressive.core.util.constants.CacheNames;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
@RequiredArgsConstructor
@CacheConfig(cacheNames = CacheNames.EQUIPMENTS)
public class EquipmentServiceImpl implements EquipmentService, EquipmentServiceInternal {

    private final EquipmentRepository equipmentRepository;
    private final EquipmentMapper equipmentMapper;

    @Override
    @Transactional(readOnly = true)
    @Cacheable
    public List<EquipmentDto> getAllEquipments() {
        log.info("Fetching all equipments");
        return equipmentRepository.findAll().stream()
                .map(equipmentMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable
    public EquipmentDto getEquipmentById(Long id) {
        log.info("Fetching equipment with id: {}", id);
        return equipmentRepository.findById(id)
                .map(equipmentMapper::toDto)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Equipment with id %s not found", id)));
    }

    @Override
    @Transactional
    public EquipmentDto createEquipment(EquipmentCreateDto equipmentCreateDto) {
        log.info("Creating new equipment with name: {}, description: {}",
                equipmentCreateDto.name(), Objects.nonNull(equipmentCreateDto.description()));
        validateUniqueName(equipmentCreateDto.name());
        Equipment entity = equipmentMapper.toEntity(equipmentCreateDto);
        Equipment savedEntity = equipmentRepository.save(entity);
        log.info("Saved equipment with id: {}", savedEntity.getId());
        return equipmentMapper.toDto(savedEntity);
    }

    @Override
    @Transactional
    public EquipmentDto updateEquipment(Long id, EquipmentUpdateDto equipmentUpdateDto) {
        log.info("Updating equipment with id: {}, new name: '{}', has description: {}",
                id, equipmentUpdateDto.name(), Objects.nonNull(equipmentUpdateDto.description()));
        Equipment equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Equipment with id %s not found", id)));

        if (equipmentUpdateDto.name() != null && !equipmentUpdateDto.name().equals(equipment.getName())) {
            validateUniqueName(equipmentUpdateDto.name());
        }
        equipmentMapper.partialUpdate(equipmentUpdateDto, equipment);
        Equipment savedEntity = equipmentRepository.save(equipment);
        log.info("Updated equipment with id: {}", savedEntity.getId());
        return equipmentMapper.toDto(savedEntity);
    }

    @Override
    @Transactional
    public void deleteEquipmentById(Long id) {
        log.info("Deleting equipment with id: {}", id);
        if (!equipmentRepository.existsById(id)) {
            throw new EntityNotFoundException(String.format("Equipment with id %s not found", id));
        }
        equipmentRepository.deleteById(id);
        log.info("Successfully deleted equipment with id: {}", id);
    }

    private void validateUniqueName(String name) {
        if (equipmentRepository.existsByName(name)) {
            throw new AlreadyExistsException(String.format("Equipment with name %s already exists", name));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Equipment> requireEquipmentsByIds(Collection<Long> ids) {
        List<Equipment> equipments = equipmentRepository.findAllById(ids);
        ValidationUtils.verifyAllIdsFound(equipments, ids, "equipment");
        return equipments;
    }
}
