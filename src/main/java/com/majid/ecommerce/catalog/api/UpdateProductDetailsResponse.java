package com.majid.ecommerce.catalog.api;

import com.majid.ecommerce.catalog.dto.CategorySummary;
import com.majid.ecommerce.catalog.dto.ProductImageResponse;

import java.util.List;

public record UpdateProductDetailsResponse(
        Long productId,
        CategorySummary category,
        String productName,
        String productSlug,
        String description,
        String brand,
        List<ProductImageResponse> productImages
        ) {
}
