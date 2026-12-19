package com.majid.ecommerce.common.storage.api;

import java.util.Map;

public record PresignedPostUpload(
        String objectKey,
        String uploadUrl,
        Map<String, String> fields,
        long expiresInSeconds
) {
}
