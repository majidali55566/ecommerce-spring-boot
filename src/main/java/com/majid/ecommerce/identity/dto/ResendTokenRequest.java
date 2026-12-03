package com.majid.ecommerce.identity.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ResendTokenRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Must be an email")
        String email
) {
}
