package com.majid.ecommerce.identity.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginUserRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Must be an email")
        String email,
        @NotBlank(message = "Password is required")
        @Size(min = 6, max = 25, message = "Password must be between 6 and 25 characters")
        String password
) {
}
