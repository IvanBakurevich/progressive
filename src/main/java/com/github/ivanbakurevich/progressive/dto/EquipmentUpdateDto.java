package com.github.ivanbakurevich.progressive.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Size;

public record EquipmentUpdateDto(
        @Size(max = 255)
        String name,

        @Size(max = 4096)
        String description
) {
    @JsonIgnore
    @AssertTrue(message = "At least one of name or description must be non-blank")
    public boolean isAtLeastOneNonBlank() {
        return (name() != null && !name().isBlank()) || (description() != null && !description().isBlank());
    }
}
