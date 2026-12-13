package com.majid.ecommerce.identity.api;

public interface IdentityUserApi {

    UserIdentity getUserIdentity(Long userId);

    void assignVendorRole(Long userId);
}
