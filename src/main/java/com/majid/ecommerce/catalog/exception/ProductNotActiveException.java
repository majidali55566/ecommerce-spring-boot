package com.majid.ecommerce.catalog.exception;

import com.majid.ecommerce.common.exceptions.BusinessException;
import org.springframework.http.HttpStatus;

import java.util.Map;

public class ProductNotActiveException extends BusinessException {
    public ProductNotActiveException(Long id) {
        super("CATALOG_PRODUCT_NOT_ACTIVE", HttpStatus.CONFLICT,
                "product %d is not active".formatted(id),
                Map.of("productId", id)
        );
    }
}
