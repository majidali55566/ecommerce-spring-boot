package com.majid.ecommerce.catalog.api;

import com.majid.ecommerce.catalog.dto.ProductImageRequest;
import com.majid.ecommerce.catalog.dto.ProductVariantRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CreateProductRequest(
        @NotNull(message = "Category ID is required")
        Long categoryId,

        @NotBlank(message = "Product name is required")
        @Size(min = 3, max = 150, message = "Product name must be between 3 and 150 characters")
        String productName,

        @Size(max = 180)
        @NotBlank(message = "Product slug is required")
        String productSlug,

        @Size(max = 5000, message = "Description cannot exceed 5000 characters")
        String description,

        @Size(max = 100)
        String brand,

        @Valid
        @NotEmpty
        @Size(max = 10, message = "Maximum 10 images allowed per product")
        List<ProductImageRequest> productImages,

        @Valid
        @NotEmpty(message = "At least one product variant is required")
        List<ProductVariantRequest> productVariants
) {
}
