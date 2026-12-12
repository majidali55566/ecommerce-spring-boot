package com.majid.ecommerce.catalog.dto;

import java.util.List;

public record ProductCreateResponse(
        Long productId,
        CategorySummary category,
        String productName,
        String productSlug,
        String description,
        String brand,
        List<ProductImageResponse> productImages,
        List<ProductVariantResponse> productVariants

        ) {
}
