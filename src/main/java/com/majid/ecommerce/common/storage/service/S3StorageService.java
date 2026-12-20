package com.majid.ecommerce.common.storage.service;

import com.majid.ecommerce.common.storage.api.PresignedPostUpload;
import com.majid.ecommerce.common.storage.api.StoredObjectMetadata;
import com.majid.ecommerce.common.storage.api.StorageService;
import com.majid.ecommerce.common.storage.config.StorageProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
@Service
@RequiredArgsConstructor
public class S3StorageService implements StorageService {

    private static final long MAX_IMAGE_BYTES = 5L * 1024 * 1024;
    private final S3Client s3Client;
    private final StorageProperties storageProperties;
    private final S3PostPolicySigner s3PostPolicySigner;




    @Override
    public boolean objectExists(String objectKey) {
        try {
            s3Client.headObject(HeadObjectRequest.builder()
                    .bucket(storageProperties.bucket())
                    .key(objectKey)
                    .build());

            return true;

        } catch (S3Exception exception) {
            if (exception.statusCode() == 404) {
                return false;
            }
            throw exception;
        }
    }

    @Override
    public StoredObjectMetadata inspectObject(String objectKey) {
        GetObjectRequest getRequest = GetObjectRequest.builder()
                .bucket(storageProperties.bucket())
                .key(objectKey)
                .range("bytes=0-11")
                .build();

        try (ResponseInputStream<GetObjectResponse> response = s3Client.getObject(getRequest)) {
            GetObjectResponse meta = response.response();

            long totalSize = parseTotalSize(meta.contentRange());
            if (totalSize <= 0 || totalSize > MAX_IMAGE_BYTES) {
                response.abort();
                throw new IllegalArgumentException("Invalid image size");
            }

            byte[] header = response.readNBytes(12);

            return new StoredObjectMetadata(totalSize, meta.contentType(), header);
        } catch (java.io.IOException exception) {
            throw new RuntimeException("Unable to inspect uploaded image", exception);
        }
    }

    private long parseTotalSize(String contentRange) {
        if (contentRange == null) {
            throw new IllegalArgumentException("Missing Content-Range");
        }
        int slash = contentRange.lastIndexOf('/');
        return Long.parseLong(contentRange.substring(slash + 1));
    }

    @Override
    public void deleteObject(String objectKey) {
        try {
            s3Client.deleteObject(DeleteObjectRequest.builder()
                    .bucket(storageProperties.bucket())
                    .key(objectKey)
                    .build());
        } catch (S3Exception exception) {
            if (exception.statusCode() != 404) {
                throw exception;
            }
        }
    }

    @Override
    public PresignedPostUpload createPresignedPost(String objectKey, String contentType) {
        return s3PostPolicySigner.createPresignedPost(objectKey,contentType);
    }


}
