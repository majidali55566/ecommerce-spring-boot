package com.majid.ecommerce.store.api;

import java.util.Optional;

public interface StoreQuery {

    Optional<StoreSummary> getActiveStore(Long storeId);
}
