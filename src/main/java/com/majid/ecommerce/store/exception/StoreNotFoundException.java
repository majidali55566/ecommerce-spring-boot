package com.majid.ecommerce.store.exception;

import com.majid.ecommerce.common.exceptions.BusinessException;
import org.springframework.http.HttpStatus;

import java.util.Map;

public class StoreNotFoundException extends BusinessException {

    private static final String ERROR_CODE = "STORE_NOT_FOUND_EXCEPTION";

    private StoreNotFoundException(String message, Map<String, Object> details) {
        super(ERROR_CODE, HttpStatus.NOT_FOUND, message, details);
    }

    public static StoreNotFoundException byStoreId(Long storeId) {
        return new StoreNotFoundException(
                "store %d not found".formatted(storeId),
                Map.of("storeId", storeId)
        );
    }

    public static StoreNotFoundException byUserId(Long userId) {
        return new StoreNotFoundException(
                "store not found for user %d".formatted(userId),
                Map.of("userId", userId)
        );
    }
}