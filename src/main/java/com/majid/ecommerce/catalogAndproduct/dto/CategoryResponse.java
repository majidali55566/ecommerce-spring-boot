package com.majid.ecommerce.catalogAndproduct.dto;

public record CategoryResponse(
        Long categoryId,
        String categoryName,
        String slug,
        boolean isActive,
        int sortOrder
) {
}
