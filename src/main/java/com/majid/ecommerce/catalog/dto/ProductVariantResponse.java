package com.majid.ecommerce.catalog.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;

public record ProductVariantResponse(
        Long variantId,
        String sku,
        BigDecimal price,
        BigDecimal compareAtPrice,
        Map<String,Object> attributes,
        VariantStatus status,
        OffsetDateTime createdAt
) {
}
