package com.majid.ecommerce.catalog.dto;

public record ProductImageUpdateRequest(
        Long imageId,
        Long uploadId,
        Integer displayOrder
) {

}
