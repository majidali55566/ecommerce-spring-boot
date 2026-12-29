package com.majid.ecommerce.catalog.api;

import java.util.Collection;
import java.util.List;

public interface CatalogQuery {
    PurchasableVariant getPurchasableVariant(Long variantId);

    List<PurchasableVariant> getPurchasableVariants(
            Collection<Long> variantIds
    );
}
