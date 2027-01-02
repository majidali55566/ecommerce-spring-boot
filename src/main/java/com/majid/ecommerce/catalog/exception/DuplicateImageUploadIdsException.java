package com.majid.ecommerce.catalog.exception;

import com.majid.ecommerce.common.exceptions.BusinessException;
import org.springframework.http.HttpStatus;

public class DuplicateImageUploadIdsException extends BusinessException {
    public DuplicateImageUploadIdsException() {
        super("CATALOG_DUPLICATE_IMAGE_UPLOAD_IDS", HttpStatus.BAD_REQUEST,
                "Duplicate image upload IDs are not allowed");
    }
}