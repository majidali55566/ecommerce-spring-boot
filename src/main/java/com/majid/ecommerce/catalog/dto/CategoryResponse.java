package com.majid.ecommerce.catalog.dto;

public record CategoryResponse(
        Long categoryId,
        String categoryName,
        String slug,
        boolean isActive,
        int sortOrder
) {
}
