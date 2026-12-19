package com.majid.ecommerce.common.storage.service;

import com.majid.ecommerce.common.storage.api.PresignedPostUpload;
import com.majid.ecommerce.common.storage.api.StoredObjectMetadata;
import com.majid.ecommerce.common.storage.api.StorageService;
import com.majid.ecommerce.common.storage.api.PresignedUploadUrl;
import com.majid.ecommerce.common.storage.config.StorageProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class S3StorageService implements StorageService {

    private final static Duration UPLOAD_URL_EXPIRATION = Duration.ofMinutes(10);
    private static final long MAX_IMAGE_BYTES = 5L * 1024 * 1024;
    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final StorageProperties storageProperties;
    private final S3PostPolicySigner s3PostPolicySigner;


    @Override
    public PresignedUploadUrl createPresignedUploadUrl(
            String objectKey,
            String contentType
    ) {
        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(storageProperties.bucket())
                .key(objectKey)
                .contentType(contentType)
                .ifNoneMatch("*")
                .build();

        PutObjectPresignRequest presignRequest =
                PutObjectPresignRequest.builder()
                        .signatureDuration(UPLOAD_URL_EXPIRATION)
                        .putObjectRequest(putObjectRequest)
                        .build();

        var presignedRequest =
                s3Presigner.presignPutObject(presignRequest);

        return new PresignedUploadUrl(
                objectKey,
                presignedRequest.url().toString(),
                UPLOAD_URL_EXPIRATION.toSeconds()
        );
    }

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
                deleteObject(objectKey);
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
        s3Client.deleteObject(DeleteObjectRequest.builder()
                .bucket(storageProperties.bucket())
                .key(objectKey)
                .build());
    }

    @Override
    public PresignedPostUpload createPresignedPost(String objectKey, String contentType) {
        return s3PostPolicySigner.createPresignedPost(objectKey,contentType);
    }


}
