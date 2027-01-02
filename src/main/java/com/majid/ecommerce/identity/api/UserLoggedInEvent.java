package com.majid.ecommerce.identity.api;

public record UserLoggedInEvent(
        Long userId,
        String guestToken
) {
}
