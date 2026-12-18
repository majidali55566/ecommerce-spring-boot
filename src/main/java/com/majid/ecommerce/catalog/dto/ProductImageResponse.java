package com.majid.ecommerce.catalog.dto;

public record ProductImageResponse(
        Long imageId,
        String url,
        String objectKey,
        Integer displayOrder
) {
}
