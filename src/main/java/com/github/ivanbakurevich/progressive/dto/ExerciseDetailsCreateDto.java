package com.github.ivanbakurevich.progressive.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

public record ExerciseDetailsCreateDto(
        @Size(max = 2000)
        String description,

        @URL
        @Size(max = 500)
        String imageUrl,

        @URL
        @Size(max = 500)
        String videoUrl,

        List<@NotBlank String> instructions,

        List<@NotBlank String> tips
) {
}
