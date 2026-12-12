package com.majid.ecommerce.catalog.dto;

public record CategorySummary(
        Long categoryId,
        String categoryName,
        String slug
) {
}
