package com.majid.ecommerce.catalog.exception;

import com.majid.ecommerce.common.exceptions.BusinessException;
import org.springframework.http.HttpStatus;

import java.util.Map;

public class UnsupportedImageTypeException extends BusinessException {
    public UnsupportedImageTypeException(String contentType) {
        super("CATALOG_UNSUPPORTED_IMAGE_TYPE", HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Unsupported image type: %s".formatted(contentType),
                Map.of("contentType", String.valueOf(contentType)));
    }
}