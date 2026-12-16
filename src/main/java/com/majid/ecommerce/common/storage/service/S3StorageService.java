package com.majid.ecommerce.common.storage.service;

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
    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final StorageProperties storageProperties;


    @Override
    public PresignedUploadUrl createPresignedUploadUrl(
            String objectKey,
            String contentType
    ) {
        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(storageProperties.bucket())
                .key(objectKey)
                .contentType(contentType)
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

        var headResponse = s3Client.headObject(
                HeadObjectRequest.builder()
                        .bucket(storageProperties.bucket())
                        .key(objectKey)
                        .build()
        );

        long contentLength = headResponse.contentLength();

        // Maximum image size: 5 MB
        if (contentLength <= 0 || contentLength > 5 * 1024 * 1024) {
            throw new IllegalArgumentException("Invalid image size");
        }

        GetObjectRequest getRequest = GetObjectRequest.builder()
                .bucket(storageProperties.bucket())
                .key(objectKey)
                .range("bytes=0-11")
                .build();

        try (ResponseInputStream<GetObjectResponse> response =
                     s3Client.getObject(getRequest)) {

            byte[] header = response.readNBytes(12);

            return new StoredObjectMetadata(
                    contentLength,
                    headResponse.contentType(),
                    header
            );

        } catch (java.io.IOException exception) {
            throw new RuntimeException("Unable to inspect uploaded image", exception);
        }
    }
    @Override
    public void deleteObject(String objectKey) {
        s3Client.deleteObject(DeleteObjectRequest.builder()
                .bucket(storageProperties.bucket())
                .key(objectKey)
                .build());
    }
}
