package com.majid.ecommerce.common.exceptions;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record ErrorResponse(
        String message,
        int status,
        @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss")
        LocalDateTime localDateTime
) {
}
