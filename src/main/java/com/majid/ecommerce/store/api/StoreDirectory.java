package com.majid.ecommerce.store.api;

import java.util.Optional;
import java.util.Set;

public interface StoreDirectory {
    Set<Long> activeStoreIds();
    Optional<Long> findActiveStoreIdBySlug(String slug);
}