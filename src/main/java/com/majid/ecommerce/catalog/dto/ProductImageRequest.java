package com.majid.ecommerce.catalog.dto;

import jakarta.validation.constraints.*;

public record ProductImageRequest(
        @NotBlank(message = "Image URL is required")
        @Size(max = 500)
        String imageUrl,

        @NotNull(message = "display order is required")
        @PositiveOrZero( message = "Display order cannot be negative")
        Integer displayOrder
) {
}
