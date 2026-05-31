package com.github.ivanbakurevich.progressive.core.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Size;

//TODO task: прописать явные сообщения валидации дто на английском,  зафиксировать в unit-тестах дто
public record EquipmentUpdateDto(
        @Size(max = 255)
        String name,

        @Size(max = 255)
        String description
) {
    @JsonIgnore
    @AssertTrue(message = "At least one of name or description must be non-blank")
    public boolean isAtLeastOneNonBlank() {
        return (name() != null && !name().isBlank()) || (description() != null && !description().isBlank());
    }
}
