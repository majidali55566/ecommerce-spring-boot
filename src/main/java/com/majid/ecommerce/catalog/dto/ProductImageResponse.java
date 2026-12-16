package com.majid.ecommerce.catalog.dto;

public record ProductImageResponse(
        Long imageId,
        String objectKey,
        Integer displayOrder

) {
}
