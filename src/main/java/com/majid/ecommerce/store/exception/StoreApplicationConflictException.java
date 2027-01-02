package com.majid.ecommerce.store.exception;

import com.majid.ecommerce.common.exceptions.BusinessException;
import org.springframework.http.HttpStatus;

public class StoreApplicationConflictException extends BusinessException {
    public StoreApplicationConflictException(String message) {
        super("STORE_APPLICATION_CONFLICT", HttpStatus.CONFLICT, message);
    }
}