package com.majid.ecommerce.identity.event;

import com.majid.ecommerce.identity.dto.OtpType;

public record OtpEmailEvent(
        String email,
        String otp,
        OtpType otpType
) {
}
