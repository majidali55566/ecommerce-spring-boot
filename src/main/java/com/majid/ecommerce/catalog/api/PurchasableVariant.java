package com.majid.ecommerce.catalog.api;

import java.math.BigDecimal;

public record PurchasableVariant(
        Long variantId,
        Long productId,
        Long storeId,
        String sku,
        String productName,
        BigDecimal price
) {
}
