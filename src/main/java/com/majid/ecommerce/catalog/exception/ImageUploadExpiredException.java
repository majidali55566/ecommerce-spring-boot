package com.majid.ecommerce.catalog.exception;

import com.majid.ecommerce.common.exceptions.BusinessException;
import org.springframework.http.HttpStatus;

import java.util.Map;

public class ImageUploadExpiredException extends BusinessException {
    public ImageUploadExpiredException(Long uploadId) {
        super("CATALOG_IMAGE_UPLOAD_EXPIRED", HttpStatus.GONE,
                "Image upload %d has expired".formatted(uploadId),
                Map.of("uploadId", uploadId));
    }
}