package com.majid.ecommerce.catalog.api;

public record ProductImageUploadResponse(
        Long uploadId,
        String objectKey,
        String uploadUrl,
        long expiresInSeconds
) {
}
