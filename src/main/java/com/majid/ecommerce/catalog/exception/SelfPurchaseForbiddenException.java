package com.majid.ecommerce.catalog.exception;

import com.majid.ecommerce.common.exceptions.BusinessException;
import org.springframework.http.HttpStatus;

public class SelfPurchaseForbiddenException extends BusinessException {
    public SelfPurchaseForbiddenException() {
        super("CATALOG_SELF_PURCHASE_FORBIDDEN", HttpStatus.FORBIDDEN,
                "You cannot purchase your own product");
    }
}