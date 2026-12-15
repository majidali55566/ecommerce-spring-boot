package com.majid.ecommerce.common.storage.api;

public record UploadUrlResponse(
        String objectKey,
        String uploadUrl,
        long expiresInSeconds
) {
}
