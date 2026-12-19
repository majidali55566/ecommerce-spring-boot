package com.majid.ecommerce.catalog.api;

import java.util.Map;

public record ProductImageUploadResponse(
        Long uploadId,
        String objectKey,
        String uploadUrl,
        Map<String, String> fields,
        long expiresInSeconds
) {
}
