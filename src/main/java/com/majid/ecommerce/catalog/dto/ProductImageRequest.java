package com.majid.ecommerce.catalog.dto;

import jakarta.validation.constraints.*;

public record ProductImageRequest(
        @NotNull(message = "uploadId is required")
        Long uploadId,
        @NotNull(message = "display order is required")
        @PositiveOrZero( message = "Display order cannot be negative")
        Integer displayOrder
) {
}
