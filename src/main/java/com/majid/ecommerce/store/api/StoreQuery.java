package com.majid.ecommerce.store.api;

import java.util.Optional;

public interface StoreQuery {

    StoreSummary getActiveStore(Long storeId);
}
