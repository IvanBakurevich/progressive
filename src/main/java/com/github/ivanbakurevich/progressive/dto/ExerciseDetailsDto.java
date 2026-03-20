package com.github.ivanbakurevich.progressive.dto;

import java.util.List;

public record ExerciseDetailsDto(
        String description,
        String imageUrl,
        String videoUrl,
        List<String> instructions,
        List<String> tips
) {
}
