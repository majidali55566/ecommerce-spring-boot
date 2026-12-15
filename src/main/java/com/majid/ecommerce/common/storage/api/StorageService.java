package com.majid.ecommerce.common.storage.api;

public interface StorageService {

    UploadUrlResponse generateUploadUrl(
            String objectKey,
            String contentType
    );

    boolean objectExists(String objectKey);

    void deleteObject(String objectKey);
}
