package com.majid.ecommerce.identity.dto;

import jakarta.validation.constraints.*;

public record RegisterUserRequest(
        @NotBlank(message = "Name is required")
        @Size(min = 3, max = 100, message = "Name must be between 3 and 100 characters")
        String firstName,
        @NotBlank(message = "Password is required")
        @Size(min = 6, max = 25, message = "Password must be between 6 and 25 characters")
        String password,
        @NotBlank(message = "Email is required")
        @Email(message = "Must be an email")
        String email,
        @Size(min = 3, max = 100, message = "Last Name must be between 3 and 100 characters")
        String lastName,
        @Pattern(
                regexp = "^(\\+92|0)?3[0-9]{9}$",
                message = "Invalid Pakistani phone number. Use 03XXXXXXXXX or +923XXXXXXXXX"
        )
        String phoneNumber
) {
}
