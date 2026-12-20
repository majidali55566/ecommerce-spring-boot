package com.majid.ecommerce.catalog.api;

import com.majid.ecommerce.catalog.dto.CategorySummary;
import com.majid.ecommerce.catalog.dto.ProductImageResponse;
import com.majid.ecommerce.catalog.dto.ProductStatus;
import com.majid.ecommerce.catalog.dto.ProductVariantResponse;

import java.util.List;

public record ProductDetailsResponse(
        Long productId,
        CategorySummary category,
        String productName,
        String productSlug,
        ProductStatus status,
        String description,
        String brand,
        List<ProductImageResponse> productImages,
        List<ProductVariantResponse> productVariants
) {
}
