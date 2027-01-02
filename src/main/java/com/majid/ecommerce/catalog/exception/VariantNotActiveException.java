package com.majid.ecommerce.catalog.exception;

import com.majid.ecommerce.common.exceptions.BusinessException;
import org.springframework.http.HttpStatus;

import java.util.Map;

public class VariantNotActiveException extends BusinessException {

    public VariantNotActiveException(Long id) {
        super("CATALOG_VARIANT_NOT_ACTIVE", HttpStatus.CONFLICT,
                "variant %d is not active".formatted(id),
                Map.of("variantId", id)
        );
    }
}
