package com.majid.ecommerce.catalog.api;

import com.majid.ecommerce.catalog.dto.ProductStatus;

public record VendorProductSummaryDto(
        Long productId,
        String productName,
        String productSlug,
        ProductStatus status,
        String categoryName,
        String imageThumbnail
) {
}
