package com.majid.ecommerce.catalog.service;


import com.majid.ecommerce.catalog.api.InitiateProductImageUploadRequest;
import com.majid.ecommerce.catalog.api.ProductImageManagement;
import com.majid.ecommerce.catalog.api.ProductImageUploadResponse;
import com.majid.ecommerce.catalog.dto.ProductImageUploadStatus;
import com.majid.ecommerce.catalog.entity.ProductImageUpload;
import com.majid.ecommerce.catalog.exception.*;
import com.majid.ecommerce.catalog.repository.ProductImageUploadRepository;
import com.majid.ecommerce.common.storage.api.PresignedPostUpload;
import com.majid.ecommerce.common.storage.api.StorageService;
import com.majid.ecommerce.common.storage.api.StoredObjectMetadata;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductImageUploadService implements ProductImageManagement {
    private final StorageService storageService;
    private final ProductImageUploadRepository productImageUploadRepository;
    private static final long UPLOAD_RECORD_EXPIRATION_HOURS = 24;

    private static final Map<String, String> EXTENSIONS = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/webp", "webp"
    );

    @Override
    public ProductImageUploadResponse initiateUpload(Long storeId, InitiateProductImageUploadRequest request) {
        String extension = EXTENSIONS.get(request.contentType());

        if (extension == null) {
            throw new UnsupportedImageTypeException(request.contentType());

        }
        String objectKey = "stores/" + storeId
                + "/products/images/"
                + UUID.randomUUID()
                + "." + extension;

        PresignedPostUpload presignedUpload = storageService.createPresignedPost(
                objectKey, request.contentType()
        );
        ProductImageUpload upload = new ProductImageUpload();
        upload.setStoreId(storeId);
        upload.setContentType(request.contentType());
        upload.setObjectKey(objectKey);
        upload.setOriginalName(request.fileName());
        upload.setStatus(ProductImageUploadStatus.PENDING_UPLOAD);
        upload.setExpiresAt(OffsetDateTime.now().plusHours(UPLOAD_RECORD_EXPIRATION_HOURS));

        ProductImageUpload savedUpload = productImageUploadRepository.save(upload);

        return new ProductImageUploadResponse(
                savedUpload.getId(),
                presignedUpload.objectKey(),
                presignedUpload.uploadUrl(),
                presignedUpload.fields(),
                presignedUpload.expiresInSeconds()
        );

    }

    @Transactional
    public List<ProductImageUpload> claimForProduct(Long storeId, List<Long> uploadIds) {
        if (uploadIds == null || uploadIds.isEmpty()) {
            return List.of();
        }

        Set<Long> uniqueIds = new LinkedHashSet<>(uploadIds);
        if (uniqueIds.size() != uploadIds.size()) {
            throw new DuplicateImageUploadIdsException();

        }
        List<ProductImageUpload> uploads = productImageUploadRepository.findAllById(uniqueIds);

        if (uploads.size() != uniqueIds.size()) {
            Set<Long> found = uploads.stream()
                    .map(ProductImageUpload::getId)
                    .collect(Collectors.toSet());
            List<Long> missing = uniqueIds.stream()
                    .filter(id -> !found.contains(id))
                    .toList();
            throw new ImageUploadNotFoundException(missing);

        }
        OffsetDateTime now = OffsetDateTime.now();

        for (ProductImageUpload upload : uploads) {
            if (!upload.getStoreId().equals(storeId)) {
                throw new ImageUploadAccessDeniedException(upload.getId());

            }
            if (upload.getStatus() != ProductImageUploadStatus.UPLOADED) {
                throw new ImageUploadInvalidStateException(upload.getId(), "Image must be uploaded and confirmed before attaching");
            }

            if (!upload.getExpiresAt().isAfter(now)) {
                throw new ImageUploadExpiredException(upload.getId());

            }
        }
        int updated = productImageUploadRepository.markAttached(uploadIds, storeId, now);
        if (updated != uniqueIds.size()) {
            throw new ImageUploadInvalidStateException("One or more Images are no longer available");
        }
        return uploads;
    }

    @Override
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void confirmUpload(Long storeId, Long uploadId) {
        ProductImageUpload upload = productImageUploadRepository.findById(uploadId)
                .orElseThrow(() -> new ImageUploadNotFoundException(uploadId));

        if (!upload.getStoreId().equals(storeId)) {
            throw new ImageUploadAccessDeniedException(uploadId);
        }
        if (upload.getStatus() == ProductImageUploadStatus.UPLOADED) return;
        if (upload.getStatus() != ProductImageUploadStatus.PENDING_UPLOAD) {
            throw new ImageUploadInvalidStateException(uploadId,
                    "Image upload is not in a confirmable state");
        }
        if (!upload.getExpiresAt().isAfter(OffsetDateTime.now()))
            throw new ImageUploadExpiredException(uploadId);

        StoredObjectMetadata metadata;
        try {
            metadata = storageService.inspectObject(upload.getObjectKey());
        } catch (S3Exception ex) {
            if (ex.statusCode() == 404) {
                throw new ImageUploadInvalidStateException(uploadId,
                        "Image file has not been uploaded to storage");
            }
            throw ex;
        }


        if (!upload.getContentType().equalsIgnoreCase(metadata.contentType())) {
            throw new InvalidImageFileException(uploadId,
                    "Image content type mismatch: declared %s, storage reported %s"
                            .formatted(upload.getContentType(), metadata.contentType()));

        }


        validateImageSignature(uploadId,metadata.fileHeader(), upload.getContentType());

        int updated = productImageUploadRepository.markUploaded(
                uploadId, storeId, metadata.contentLength(), OffsetDateTime.now());
        if (updated != 1) {
            throw new ImageUploadInvalidStateException(uploadId,
                    "Image upload is no longer pending");
        }

    }

    private void validateImageSignature(Long uploadId,byte[] header, String contentType) {

        boolean valid = switch (contentType) {
            case "image/jpeg" -> header.length >= 3
                    && (header[0] & 0xFF) == 0xFF
                    && (header[1] & 0xFF) == 0xD8
                    && (header[2] & 0xFF) == 0xFF;

            case "image/png" -> header.length >= 8
                    && (header[0] & 0xFF) == 0x89
                    && header[1] == 0x50
                    && header[2] == 0x4E
                    && header[3] == 0x47
                    && header[4] == 0x0D
                    && header[5] == 0x0A
                    && header[6] == 0x1A
                    && header[7] == 0x0A;

            case "image/webp" -> header.length >= 12
                    && header[0] == 'R'
                    && header[1] == 'I'
                    && header[2] == 'F'
                    && header[3] == 'F'
                    && header[8] == 'W'
                    && header[9] == 'E'
                    && header[10] == 'B'
                    && header[11] == 'P';

            default -> false;
        };

        if (!valid) {
            throw new InvalidImageFileException(uploadId,
                    "File content does not match the declared image type: " + contentType);
        }
    }
}
