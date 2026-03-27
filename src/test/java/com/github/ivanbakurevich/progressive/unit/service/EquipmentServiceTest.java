package com.github.ivanbakurevich.progressive.unit.service;

import com.github.ivanbakurevich.progressive.annotation.Unit;
import com.github.ivanbakurevich.progressive.dto.EquipmentCreateDto;
import com.github.ivanbakurevich.progressive.dto.EquipmentDto;
import com.github.ivanbakurevich.progressive.dto.EquipmentUpdateDto;
import com.github.ivanbakurevich.progressive.entity.Equipment;
import com.github.ivanbakurevich.progressive.exception.AlreadyExistsException;
import com.github.ivanbakurevich.progressive.exception.EntityNotFoundException;
import com.github.ivanbakurevich.progressive.mapper.EquipmentMapper;
import com.github.ivanbakurevich.progressive.repository.EquipmentRepository;
import com.github.ivanbakurevich.progressive.service.impl.EquipmentServiceImpl;
import com.github.ivanbakurevich.progressive.util.mockito.MockitoAnswers;
import org.instancio.Instancio;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.instancio.Select.field;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@Unit
@DisplayName("Unit: EquipmentService test")
@ExtendWith(MockitoExtension.class)
class EquipmentServiceTest {

    @Mock
    private EquipmentRepository equipmentRepository;

    @Spy
    private EquipmentMapper equipmentMapper = Mappers.getMapper(EquipmentMapper.class);

    @InjectMocks
    private EquipmentServiceImpl equipmentService;

    @Test
    void getAllEquipments_ShouldReturnDtos() {
        int size = 4;
        var equipments = Instancio.ofList(Equipment.class).size(size).create();
        when(equipmentRepository.findAll()).thenReturn(equipments);

        var result = equipmentService.getAllEquipments();

        assertThat(result)
                .hasSize(size)
                .zipSatisfy(equipments, (dto, entity) -> {
                    assertThat(dto.id()).isEqualTo(entity.getId());
                    assertThat(dto.name()).isEqualTo(entity.getName());
                    assertThat(dto.description()).isEqualTo(entity.getDescription());
                });
        verify(equipmentRepository).findAll();
        verify(equipmentMapper, times(size)).toDto(any(Equipment.class));
        verifyNoMoreInteractions(equipmentRepository);
        verifyNoMoreInteractions(equipmentMapper);
    }

    @Test
    void getAllEquipments_EmptyResult() {
        when(equipmentRepository.findAll()).thenReturn(Collections.emptyList());

        List<EquipmentDto> result = equipmentService.getAllEquipments();

        assertThat(result).isEmpty();
        verify(equipmentRepository).findAll();
        verify(equipmentMapper, never()).toDto(any(Equipment.class));
        verifyNoMoreInteractions(equipmentRepository);
        verifyNoMoreInteractions(equipmentMapper);
    }

    @Test
    void getEquipmentById_WhenExists_ReturnsEquipment() {
        Equipment equipment = Instancio.create(Equipment.class);
        Long id = equipment.getId();
        when(equipmentRepository.findById(id)).thenReturn(Optional.of(equipment));

        var result = equipmentService.getEquipmentById(id);

        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(equipment.getId());
        assertThat(result.name()).isEqualTo(equipment.getName());
        assertThat(result.description()).isEqualTo(equipment.getDescription());

        verify(equipmentRepository).findById(id);
        verify(equipmentMapper, times(1)).toDto(equipment);
        verifyNoMoreInteractions(equipmentRepository);
        verifyNoMoreInteractions(equipmentMapper);
    }

    @Test
    void getEquipmentById_WhenNotExists_ThrowsException() {
        Equipment equipment = Instancio.create(Equipment.class);
        Long id = equipment.getId();
        when(equipmentRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> equipmentService.getEquipmentById(id))
                .isInstanceOf(EntityNotFoundException.class);

        verify(equipmentRepository).findById(id);
        verifyNoMoreInteractions(equipmentRepository);
        verifyNoInteractions(equipmentMapper);
    }

    @Test
    void createEquipment_WhenNameUnique_ReturnsDto() {
        EquipmentCreateDto dto = Instancio.create(EquipmentCreateDto.class);
        when(equipmentRepository.existsByName(dto.name())).thenReturn(false);
        when(equipmentRepository.save(any())).thenAnswer(MockitoAnswers.returnWithId());

        var result = equipmentService.createEquipment(dto);

        assertThat(result).isNotNull();
        assertThat(result.id()).isNotNull();
        assertThat(result.name()).isEqualTo(dto.name());
        assertThat(result.description()).isEqualTo(dto.description());

        verify(equipmentRepository).existsByName(dto.name());
        verify(equipmentRepository).save(any());
        verify(equipmentMapper).toEntity(dto);
        verify(equipmentMapper).toDto(any(Equipment.class));
        verifyNoMoreInteractions(equipmentRepository);
        verifyNoMoreInteractions(equipmentMapper);
    }

    @Test
    void createEquipment_WhenNameExists_ThrowsException() {
        EquipmentCreateDto dto = Instancio.create(EquipmentCreateDto.class);
        when(equipmentRepository.existsByName(dto.name())).thenReturn(true);

        assertThatThrownBy(() -> equipmentService.createEquipment(dto))
                .isInstanceOf(AlreadyExistsException.class);

        verify(equipmentRepository).existsByName(dto.name());
        verify(equipmentRepository, never()).save(any());
        verifyNoMoreInteractions(equipmentRepository);
        verifyNoInteractions(equipmentMapper);
    }

    @Test
    void updateEquipment_NonExistentId_ThrowsException() {
        Long id = 1L;
        EquipmentUpdateDto dto = Instancio.create(EquipmentUpdateDto.class);
        when(equipmentRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> equipmentService.updateEquipment(id, dto))
                .isInstanceOf(EntityNotFoundException.class);

        verify(equipmentRepository).findById(id);
        verifyNoMoreInteractions(equipmentRepository);
    }

    @Test
    void updateEquipment_NameTakenByAnotherEquipment_ThrowsException() {
        Long id = 1L;
        EquipmentUpdateDto dto = Instancio.create(EquipmentUpdateDto.class);
        when(equipmentRepository.findById(id)).thenReturn(Optional.of(Instancio.create(Equipment.class)));
        when(equipmentRepository.existsByName(dto.name())).thenReturn(true);

        assertThatThrownBy(() -> equipmentService.updateEquipment(id, dto))
                .isInstanceOf(AlreadyExistsException.class);

        verify(equipmentRepository).findById(id);
        verify(equipmentRepository).existsByName(dto.name());
        verify(equipmentRepository, never()).save(any());
        verifyNoMoreInteractions(equipmentRepository);
    }

    @Test
    void updateEquipment_NameNotProvided_PartialUpdateAndSave() {
        Equipment originalEntity = Instancio.create(Equipment.class);
        Long id = originalEntity.getId();
        EquipmentUpdateDto dto = Instancio.of(EquipmentUpdateDto.class)
                .set(field(EquipmentUpdateDto::name), null)
                .create();

        when(equipmentRepository.findById(id)).thenReturn(Optional.of(originalEntity));
        when(equipmentRepository.save(any())).thenAnswer(MockitoAnswers.identity());

        var result = equipmentService.updateEquipment(id, dto);

        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(id);
        assertThat(result.name()).isEqualTo(originalEntity.getName());
        assertThat(result.description()).isEqualTo(dto.description());

        verify(equipmentRepository).findById(id);
        verify(equipmentRepository, never()).existsByName(any());
        verify(equipmentRepository).save(any());
        verifyNoMoreInteractions(equipmentRepository);

        verify(equipmentMapper).partialUpdate(eq(dto), any(Equipment.class));
    }

    @Test
    void updateEquipment_NameUnchanged_UpdateAndSave() {
        Equipment originalEntity = Instancio.create(Equipment.class);
        Long id = originalEntity.getId();
        String name = originalEntity.getName();
        EquipmentUpdateDto dto = Instancio.of(EquipmentUpdateDto.class)
                .set(field(EquipmentUpdateDto::name), name)
                .create();

        when(equipmentRepository.findById(id)).thenReturn(Optional.of(originalEntity));
        when(equipmentRepository.save(any())).thenAnswer(MockitoAnswers.identity());

        var result = equipmentService.updateEquipment(id, dto);

        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(id);
        assertThat(result.name()).isEqualTo(originalEntity.getName());
        assertThat(result.description()).isEqualTo(dto.description());

        verify(equipmentRepository).findById(id);
        verify(equipmentRepository, never()).existsByName(any());
        verify(equipmentRepository).save(any());
        verifyNoMoreInteractions(equipmentRepository);

        verify(equipmentMapper).partialUpdate(eq(dto), any(Equipment.class));
    }

    @Test
    void updateEquipment_NameChanged_UpdateAndSave() {
        Equipment originalEntity = Instancio.create(Equipment.class);
        Long id = originalEntity.getId();
        EquipmentUpdateDto dto = Instancio.create(EquipmentUpdateDto.class);

        when(equipmentRepository.findById(id)).thenReturn(Optional.of(originalEntity));
        when(equipmentRepository.save(any())).thenAnswer(MockitoAnswers.identity());
        when(equipmentRepository.existsByName(dto.name())).thenReturn(false);

        var result = equipmentService.updateEquipment(id, dto);

        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(id);
        assertThat(result.name()).isEqualTo(dto.name());
        assertThat(result.description()).isEqualTo(dto.description());

        verify(equipmentRepository).findById(id);
        verify(equipmentRepository).existsByName(any());
        verify(equipmentRepository).save(any());
        verifyNoMoreInteractions(equipmentRepository);

        verify(equipmentMapper).partialUpdate(eq(dto), any(Equipment.class));
    }

    @Test
    void deleteEquipmentById_WhenExists_ReturnsDto() {
        Long id = 1L;
        when(equipmentRepository.existsById(id)).thenReturn(true);

        equipmentService.deleteEquipmentById(id);

        verify(equipmentRepository).existsById(id);
        verify(equipmentRepository).deleteById(id);
        verifyNoMoreInteractions(equipmentRepository);
        verifyNoInteractions(equipmentMapper);
    }

    @Test
    void deleteEquipmentById_WhenNotExists_ThrowsException() {
        Long id = 1L;
        when(equipmentRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> equipmentService.deleteEquipmentById(id))
                .isInstanceOf(EntityNotFoundException.class);

        verify(equipmentRepository).existsById(id);
        verify(equipmentRepository, never()).deleteById(id);
        verifyNoMoreInteractions(equipmentRepository);
        verifyNoInteractions(equipmentMapper);
    }

    @Test
    void requireEquipmentsByIds_WhenExists_ReturnsResult() {
        Set<Long> ids = Set.of(1L, 2L, 3L);
        AtomicLong counter = new AtomicLong(0);
        List<Equipment> equipments = Instancio.ofList(Equipment.class).size(3)
                .supply(field(Equipment::getId), counter::incrementAndGet)
                .create();
        when(equipmentRepository.findAllById(ids)).thenReturn(equipments);

        List<Equipment> result = equipmentService.requireEquipmentsByIds(ids);
        assertThat(result)
                .isNotNull()
                .containsExactlyInAnyOrderElementsOf(equipments);
    }

    @Test
    void requireEquipmentsByIds_WhenNotAllExists_ThrowsException() {
        Set<Long> ids = Set.of(1L, 2L, 3L);
        AtomicLong counter = new AtomicLong(0);
        List<Equipment> equipments = Instancio.ofList(Equipment.class).size(2)
                .supply(field(Equipment::getId), counter::incrementAndGet)
                .create();
        when(equipmentRepository.findAllById(ids)).thenReturn(equipments);

        assertThatThrownBy(() -> equipmentService.requireEquipmentsByIds(ids))
                .isInstanceOf(EntityNotFoundException.class);
    }


}
