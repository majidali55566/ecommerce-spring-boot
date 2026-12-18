package com.majid.ecommerce.catalog.dto;

import java.util.List;

public record UpdateProductDetailsRequest(
        Long categoryId,
        String productName,
        String productSlug,
        String description,
        String brand,
        List<ProductImageUpdateRequest> productImages
) {
}
