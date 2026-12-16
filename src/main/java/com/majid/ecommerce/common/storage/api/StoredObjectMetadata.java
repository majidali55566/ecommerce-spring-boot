package com.majid.ecommerce.common.storage.api;

public record StoredObjectMetadata(
        long  contentLength,
        String contentType,
        byte[] fileHeader
) {
}
