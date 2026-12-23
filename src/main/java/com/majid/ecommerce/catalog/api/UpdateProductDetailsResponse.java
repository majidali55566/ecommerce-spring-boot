package com.majid.ecommerce.catalog.api;

import com.majid.ecommerce.catalog.dto.CategorySummary;
import com.majid.ecommerce.catalog.dto.ProductImageResponse;
import com.majid.ecommerce.catalog.dto.ProductImageUpdateRequest;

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
    public static record UpdateProductDetailsRequest(
            Long categoryId,
            String productName,
            String productSlug,
            String description,
            String brand,
            List<ProductImageUpdateRequest> productImages
    ) {
    }
}
