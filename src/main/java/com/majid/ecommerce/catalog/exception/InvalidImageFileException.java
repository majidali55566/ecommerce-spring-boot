package com.majid.ecommerce.catalog.exception;

import com.majid.ecommerce.common.exceptions.BusinessException;
import org.springframework.http.HttpStatus;

import java.util.Map;

public class InvalidImageFileException extends BusinessException {
    public InvalidImageFileException(Long uploadId, String reason) {
        super("CATALOG_INVALID_IMAGE_FILE", HttpStatus.BAD_REQUEST, reason,
                Map.of("uploadId", uploadId));
    }
}