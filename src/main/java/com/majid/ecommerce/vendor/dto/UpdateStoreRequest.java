package com.majid.ecommerce.vendor.dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateStoreRequest(
        @Size(min = 3, max = 100, message = "Name must be between 3 and 100 characters")
        String storeName,

        @Email(message = "Must be an email")
        String businessEmail,

        @Pattern(
                regexp = "^(\\+92|0)?3[0-9]{9}$",
                message = "Invalid Pakistani phone number. Use 03XXXXXXXXX or +923XXXXXXXXX"
        )
        String businessPhone,

        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        String description,
        @Size(max = 500, message = "Logo URL must not exceed 500 characters")
        String logoUrl

) {
}

