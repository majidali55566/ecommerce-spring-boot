package com.majid.ecommerce.common.storage.api;

public record PresignedUploadUrl(
        String objectKey,
        String uploadUrl,
        long expiresInSeconds
) {
}
