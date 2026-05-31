package com.github.ivanbakurevich.progressive.core.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EquipmentCreateDto(
        @NotBlank(message = "Name must not be blank")
        @Size(max = 255, message = "Name must be up to 255 characters")
        String name,

        @Size(max = 255, message = "Description must be up to 255 characters")
        String description
) {
}
