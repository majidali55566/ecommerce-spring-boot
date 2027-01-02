package com.majid.ecommerce.catalog.exception;

import com.majid.ecommerce.common.exceptions.BusinessException;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Map;

public class ImageUploadNotFoundException extends BusinessException {

    public ImageUploadNotFoundException(Long uploadId) {
        super("CATALOG_IMAGE_UPLOAD_NOT_FOUND", HttpStatus.NOT_FOUND,
                "Image upload %d not found".formatted(uploadId),
                Map.of("uploadId", uploadId));
    }

    public ImageUploadNotFoundException(List<Long> missingIds) {
        super("CATALOG_IMAGE_UPLOAD_NOT_FOUND", HttpStatus.NOT_FOUND,
                "Image uploads not found: %s".formatted(missingIds),
                Map.of("uploadIds", missingIds));
    }
}