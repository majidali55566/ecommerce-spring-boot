package com.majid.ecommerce.identity.dto;

import com.majid.ecommerce.identity.OtpType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record VerifyEmailRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Must be an email")
        String email,
        @NotBlank(message = "Otp is required")
        @Size(min = 6,max = 6,message = "6 digit otp is required")
        String otp,
        OtpType otpType
) {
}
