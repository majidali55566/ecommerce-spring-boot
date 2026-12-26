package com.majid.ecommerce.store.api;

public interface StoreManagement {
    VendorResponse applyForStore(ApplyStoreRequest request,Long userId);
    Long requireActiveStoreId(Long userId);
    boolean isStoreActive(Long storeId);
     VendorResponse me(Long userId);
    VendorResponse updateStore(UpdateStoreRequest request,Long userId);
}
