package com.majid.ecommerce.catalog.api;

import com.majid.ecommerce.catalog.dto.ProductStatus;

import java.time.OffsetDateTime;

public record VendorProductSummaryDto(
        Long productId,
        String productName,
        String productSlug,
        ProductStatus status,
        OffsetDateTime createdAt,
        String categoryName,
        String imageThumbnail
) {
}
