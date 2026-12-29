package com.majid.ecommerce.store.api;

public record StoreSummary(
        Long storeId,
        String storeName,
        String slug,
        String logoUrl,
        StoreStatus storeStatus
) {
}
