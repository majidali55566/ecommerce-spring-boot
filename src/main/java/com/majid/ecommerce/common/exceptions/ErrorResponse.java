package com.majid.ecommerce.common.exceptions;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(
        String code,
        String message,
        int status,
        Map<String,Object> details,
        @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss")
        LocalDateTime timestamp
) {
        public static ErrorResponse of(String code, String message, int status) {
                return new ErrorResponse(code, message, status, null, LocalDateTime.now());
        }

        public static ErrorResponse of(String code, String message, int status,
                                       Map<String, Object> details) {
                return new ErrorResponse(code, message, status, details, LocalDateTime.now());
        }
}
