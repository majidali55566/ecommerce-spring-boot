package com.majid.ecommerce.store.exception;

import com.majid.ecommerce.common.exceptions.BusinessException;
import org.springframework.http.HttpStatus;

import java.util.Map;

public class StoreNotActiveException extends BusinessException {
    public StoreNotActiveException(Long storeId){
        super("STORE_NOT_ACTIVE", HttpStatus.CONFLICT,
                "store %d is not active".formatted(storeId),
                Map.of("storeId", storeId)
        );
    }
}
