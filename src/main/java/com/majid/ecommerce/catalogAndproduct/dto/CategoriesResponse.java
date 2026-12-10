package com.majid.ecommerce.catalogAndproduct.dto;

import java.util.ArrayList;
import java.util.List;

public record CategoriesResponse(
        Long categoryId,
        String categoryName,
        String slug,
        boolean isActive,
        int sortOrder,
        List<CategoriesResponse> children
) {
    public CategoriesResponse(
            Long categoryId,
            String categoryName,
            String slug,
            boolean isActive,
            int sortOrder
    ) {
        this(categoryId, categoryName, slug, isActive, sortOrder, new ArrayList<>());
    }
}
