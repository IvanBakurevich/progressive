package com.github.ivanbakurevich.progressive.core.unit.dto;

import com.github.ivanbakurevich.progressive.core.annotation.Unit;
import com.github.ivanbakurevich.progressive.core.dto.EquipmentCreateDto;
import org.instancio.Instancio;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.instancio.Select.field;

@Unit
@DisplayName("Unit: EquipmentCreateDto validation test")
class EquipmentCreateDtoValidationTest extends BaseValidationTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "    "})
    @DisplayName("name: should fail when blank")
    void whenNameIsBlank_thenValidationFails(String name) {
        EquipmentCreateDto dto = Instancio.of(EquipmentCreateDto.class)
                .set(field(EquipmentCreateDto::name), name)
                .create();
        var violations = validate(dto);
        assertThat(violations).isNotEmpty();
        assertHasError(violations, "name", "must not be blank");
    }

    @ParameterizedTest
    @ValueSource(ints = {256, 300, 1000})
    @DisplayName("name: should fail when length exceeds 255")
    void whenNameIsTooLong_thenValidationFails(int length) {
        EquipmentCreateDto dto = Instancio.of(EquipmentCreateDto.class)
                .generate(field(EquipmentCreateDto::name),
                        gen -> gen.string().length(length))
                .create();
        var violations = validate(dto);
        assertHasError(violations, "name", "must be up to 255");
    }

    @ParameterizedTest
    @ValueSource(ints = {256, 300, 1000})
    @DisplayName("description: should fail when length exceeds 255")
    void whenDescriptionIsTooLong_thenValidationFails(int length) {
        EquipmentCreateDto dto = Instancio.of(EquipmentCreateDto.class)
                .generate(field(EquipmentCreateDto::description),
                        gen -> gen.string().length(length))
                .create();
        var violations = validate(dto);
        assertHasError(violations, "description", "must be up to 255");
    }


    @ParameterizedTest
    @ValueSource(ints = {1, 2, 100, 255})
    @DisplayName("name: should pass when length is uo to 255")
    void whenNameHasAllowedLength_thenNoViolations(int length) {
        EquipmentCreateDto dto = Instancio.of(EquipmentCreateDto.class)
                .generate(field(EquipmentCreateDto::name),
                        gen -> gen.string().length(length).mixedCase())
                .create();
        var violations = validate(dto);
        assertThat(violations).as("todo").isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 100, 255})
    @DisplayName("description: should pass when length is uo to 255")
    void whenDescriptionHasAllowedLength_thenNoViolations(int length) {
        EquipmentCreateDto dto = Instancio.of(EquipmentCreateDto.class)
                .generate(field(EquipmentCreateDto::description),
                        gen -> gen.string().length(length).mixedCase())
                .create();
        var violations = validate(dto);
        assertThat(violations).as("todo").isEmpty();
    }

    @Test
    @DisplayName("valid dto: should pass")
    void whenDtoIsValid_thenNoViolations() {
        EquipmentCreateDto dto = Instancio.create(EquipmentCreateDto.class);
        var violations = validate(dto);
        assertThat(violations).isEmpty();
    }
}
