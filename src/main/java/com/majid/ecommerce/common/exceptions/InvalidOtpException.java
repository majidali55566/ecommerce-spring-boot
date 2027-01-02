package com.majid.ecommerce.common.exceptions;

import org.springframework.http.HttpStatus;

public class InvalidOtpException extends BusinessException {
    public InvalidOtpException(String message) {
        super("INVALID_OTP", HttpStatus.BAD_REQUEST, message);
    }
}
