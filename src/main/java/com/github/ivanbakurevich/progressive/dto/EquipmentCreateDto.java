package com.github.ivanbakurevich.progressive.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EquipmentCreateDto(
        @NotBlank(message = "Name must not be blank")
        @Size(max = 255)
        String name,

        @Size(max = 4096)
        String description
) {
}
