package com.github.ivanbakurevich.progressive.core.unit.mapper;

import com.github.ivanbakurevich.progressive.core.annotation.Unit;
import com.github.ivanbakurevich.progressive.core.dto.EquipmentCreateDto;
import com.github.ivanbakurevich.progressive.core.dto.EquipmentDto;
import com.github.ivanbakurevich.progressive.core.dto.EquipmentUpdateDto;
import com.github.ivanbakurevich.progressive.core.entity.Equipment;
import com.github.ivanbakurevich.progressive.core.mapper.EquipmentMapper;
import org.instancio.Instancio;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.assertj.core.api.Assertions.assertThat;

@Unit
@DisplayName("Unit: EquipmentMapper test")
class EquipmentMapperTest {

    private final EquipmentMapper mapper = Mappers.getMapper(EquipmentMapper.class);

    @Test
    @DisplayName("toEntity: should map DTO to Entity and ignore ID and auditInfo")
    void toEntity_ShouldMapCorrectly() {
        EquipmentCreateDto dto = Instancio.create(EquipmentCreateDto.class);

        Equipment entity = mapper.toEntity(dto);

        assertThat(entity).isNotNull();
        assertThat(entity.getId()).as("ID must be ignored").isNull();
        assertThat(entity.getName()).isEqualTo(dto.name());
        assertThat(entity.getAuditInfo())
                .isNotNull()
                .extracting("createdAt", "updatedAt", "createdBy", "updatedBy")
                .as("All audit fields must be ignored")
                .containsOnlyNulls();
    }

    @Test
    @DisplayName("partialUpdate: should ignore null fields in DTO")
    void partialUpdate_ShouldIgnoreNullFields() {

        Equipment entity = Instancio.create(Equipment.class);
        Long originalId = entity.getId();
        String originalDescription = entity.getDescription();
        EquipmentUpdateDto updateDto = new EquipmentUpdateDto("New name", null);

        mapper.partialUpdate(updateDto, entity);

        assertThat(entity.getId()).as("ID must remain unchanged").isEqualTo(originalId);
        assertThat(entity.getName()).as("Name should be updated from DTO").isEqualTo(updateDto.name());
        assertThat(entity.getDescription()).as("Description should not be overwritten by null").isEqualTo(originalDescription);
    }

    @Test
    @DisplayName("partialUpdate: should update all fields in DTO")
    void partialUpdate_ShouldUpdateAllFields() {

        Equipment entity = Instancio.create(Equipment.class);
        Long originalId = entity.getId();
        EquipmentUpdateDto updateDto = new EquipmentUpdateDto("New name", "New description");

        mapper.partialUpdate(updateDto, entity);

        assertThat(entity.getId()).as("ID must remain unchanged").isEqualTo(originalId);
        assertThat(entity.getName()).as("Name should be updated from DTO").isEqualTo(updateDto.name());
        assertThat(entity.getDescription()).as("Description should be updated from DTO").isEqualTo(updateDto.description());
    }

    @Test
    @DisplayName("toDto: should map Entity to DTO")
    void toDto_ShouldMapCorrectly() {
        Equipment entity = Instancio.create(Equipment.class);

        EquipmentDto dto = mapper.toDto(entity);

        assertThat(dto.id()).isEqualTo(entity.getId());
        assertThat(dto.name()).isEqualTo(entity.getName());
        assertThat(dto.description()).isEqualTo(entity.getDescription());
    }

    @Test
    @DisplayName("toDto: should map Entity without description to DTO")
    void toDto_WithoutDescription_ShouldMapCorrectly() {
        Equipment entity = Instancio.create(Equipment.class);
        entity.setDescription(null);

        EquipmentDto dto = mapper.toDto(entity);

        assertThat(dto.id()).isEqualTo(entity.getId());
        assertThat(dto.name()).isEqualTo(entity.getName());
        assertThat(dto.description()).isNull();
    }
}
