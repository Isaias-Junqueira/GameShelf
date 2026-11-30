package com.gameshelf.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record GameRequest(
        @NotBlank(message = "title is required")
        @Size(max = 160, message = "title must have at most 160 characters")
        String title,

        @NotNull(message = "releaseYear is required")
        @Min(value = 1950, message = "releaseYear must be at least 1950")
        @Max(value = 2100, message = "releaseYear must be at most 2100")
        Integer releaseYear,

        @NotNull(message = "studioId is required")
        Long studioId
) {
}
