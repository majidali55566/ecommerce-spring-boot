package com.majid.ecommerce.common.storage.service;

import com.majid.ecommerce.common.storage.api.StorageService;
import com.majid.ecommerce.common.storage.api.UploadUrlResponse;
import com.majid.ecommerce.common.storage.config.StorageProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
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
    public UploadUrlResponse generateUploadUrl(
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

        return new UploadUrlResponse(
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
    public void deleteObject(String objectKey) {
        s3Client.deleteObject(DeleteObjectRequest.builder()
                .bucket(storageProperties.bucket())
                .key(objectKey)
                .build());
    }
}
