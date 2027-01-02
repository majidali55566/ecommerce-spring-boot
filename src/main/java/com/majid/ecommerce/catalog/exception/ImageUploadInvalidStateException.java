package com.majid.ecommerce.catalog.exception;

import com.majid.ecommerce.common.exceptions.BusinessException;
import org.springframework.http.HttpStatus;

import java.util.Map;

public class ImageUploadInvalidStateException extends BusinessException {

    public ImageUploadInvalidStateException(String reason) {
        super("CATALOG_IMAGE_UPLOAD_INVALID_STATE", HttpStatus.CONFLICT, reason);
    }

    public ImageUploadInvalidStateException(Long uploadId, String reason) {
        super("CATALOG_IMAGE_UPLOAD_INVALID_STATE", HttpStatus.CONFLICT, reason,
                Map.of("uploadId", uploadId));
    }
}