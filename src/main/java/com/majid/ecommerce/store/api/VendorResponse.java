package com.majid.ecommerce.store.api;

import java.time.OffsetDateTime;


public record VendorResponse(
        Long storeId,
        Long userId,
        String storeName,
        String businessEmail,
        String businessPhone,
        String slug,
        String description,
        String logoUrl,
        StoreStatus storeStatus,
        OffsetDateTime createdAt) {
}
