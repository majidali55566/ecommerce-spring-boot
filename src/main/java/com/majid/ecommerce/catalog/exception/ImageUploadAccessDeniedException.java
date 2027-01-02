package com.majid.ecommerce.catalog.exception;

import com.majid.ecommerce.common.exceptions.BusinessException;
import org.springframework.http.HttpStatus;

import java.util.Map;

public class ImageUploadAccessDeniedException extends BusinessException
{
    public ImageUploadAccessDeniedException(Long uploadId) {
        super("CATALOG_IMAGE_UPLOAD_ACCESS_DENIED", HttpStatus.FORBIDDEN,
                "You cannot attach another vendor's image",
                Map.of("uploadId", uploadId));
    }
}