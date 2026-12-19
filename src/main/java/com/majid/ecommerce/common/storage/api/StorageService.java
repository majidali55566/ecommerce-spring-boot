package com.majid.ecommerce.common.storage.api;

public interface StorageService {

    PresignedUploadUrl createPresignedUploadUrl(
            String objectKey,
            String contentType
    );

    boolean objectExists(String objectKey);
    StoredObjectMetadata inspectObject(String objectKey);
    void deleteObject(String objectKey);

    PresignedPostUpload createPresignedPost(
            String objectKey,
            String contentType
    );
}
