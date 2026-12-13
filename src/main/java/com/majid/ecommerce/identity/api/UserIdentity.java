package com.majid.ecommerce.identity.api;

import java.util.Set;

public record UserIdentity(
        long userId,
        String firstName,
        String email,
        boolean isVerified,
        Set<String> roles
) {
}
