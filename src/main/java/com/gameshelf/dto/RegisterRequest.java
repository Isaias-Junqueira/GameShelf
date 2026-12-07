package com.gameshelf.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "username is required")
        @Size(min = 3, max = 30, message = "username must contain 3 to 30 characters")
        @Pattern(
                regexp = "^[a-zA-Z0-9_-]+$",
                message = "username may contain only letters, numbers, underscores, and hyphens"
        )
        String username,

        @NotBlank(message = "email is required")
        @Email(message = "email must be valid")
        @Size(max = 254, message = "email must contain at most 254 characters")
        String email,

        @NotBlank(message = "password is required")
        @Size(min = 12, max = 72, message = "password must contain 12 to 72 characters")
        String password
) {
}
