package com.gameshelf.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "username is required")
        @Size(max = 100, message = "username must have at most 100 characters")
        String username,

        @NotBlank(message = "password is required")
        @Size(max = 256, message = "password must have at most 256 characters")
        String password
) {
}
