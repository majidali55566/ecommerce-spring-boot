package com.majid.ecommerce.common.exceptions;

import org.springframework.http.HttpStatus;

public class TooManyRequestsException extends BusinessException {
    public TooManyRequestsException(String message) {
        super("TOO_MANY_REQUESTS", HttpStatus.TOO_MANY_REQUESTS, message);
    }
}
