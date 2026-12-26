package com.majid.ecommerce.catalog.api;

import com.majid.ecommerce.catalog.dto.VariantStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;

public record ProductVariantResponse(
        Long variantId,
        String sku,
        BigDecimal price,
        BigDecimal compareAtPrice,
        Map<String,String> attributes,
        VariantStatus status,
        OffsetDateTime createdAt
) {
}
