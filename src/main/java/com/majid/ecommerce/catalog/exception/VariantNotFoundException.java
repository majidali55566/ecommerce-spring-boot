package com.majid.ecommerce.catalog.exception;

import com.majid.ecommerce.common.exceptions.BusinessException;
import org.springframework.http.HttpStatus;

import java.util.Map;

public class VariantNotFoundException extends BusinessException {
    public VariantNotFoundException(Long variantId) {
        super("CATALOG_VARIANT_NOT_FOUND",
                HttpStatus.NOT_FOUND,
                "Variant %d was not found".formatted(variantId),
                Map.of("variantId",variantId)
        );
    }
}