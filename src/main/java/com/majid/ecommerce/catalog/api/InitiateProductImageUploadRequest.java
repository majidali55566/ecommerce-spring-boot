package com.majid.ecommerce.catalog.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record InitiateProductImageUploadRequest(
        @NotBlank
        String fileName,
        @NotBlank
        @Pattern(
                regexp = "image/(jpeg|png|webp)",
                message = "Only Jpeg,Png and Webp images are allowed"
        )
        String contentType
) {
}
