package com.gameshelf.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EmailVerificationRequest(
        @NotBlank(message = "token is required")
        @Size(max = 128, message = "token is too long")
        String token
) {
}
