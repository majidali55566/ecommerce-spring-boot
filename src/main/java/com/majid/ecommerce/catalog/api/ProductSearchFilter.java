package com.majid.ecommerce.catalog.api;

import java.math.BigDecimal;
import java.util.List;

public record ProductSearchFilter(
         Long storeId,
         String storeSlug,
         String categoryName,
         Long categoryId,
         String categorySlug,
         String search,
         List<String> brands,
         BigDecimal minPrice,
         BigDecimal maxPrice
) {
}
