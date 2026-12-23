package com.majid.ecommerce.catalog.api;



import java.time.Instant;


public record VendorProductSummaryDto(
        Long productId,
        String productName,
        String productSlug,
        String status,
        Instant createdAt,
        String categoryName,
        String coverImageKey
) {
}
