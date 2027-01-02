package com.majid.ecommerce.store.service;

import com.majid.ecommerce.store.api.StoreQuery;
import com.majid.ecommerce.store.api.StoreStatus;
import com.majid.ecommerce.store.api.StoreSummary;
import com.majid.ecommerce.store.entity.Store;
import com.majid.ecommerce.store.exception.StoreNotActiveException;
import com.majid.ecommerce.store.exception.StoreNotFoundException;
import com.majid.ecommerce.store.mapper.StoreMapper;
import com.majid.ecommerce.store.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class StoreQueryService implements StoreQuery {
    private final StoreRepository storeRepository;
    private final StoreMapper storeMapper;

    @Override
    public StoreSummary getActiveStore(Long storeId) {
        Store store = storeRepository.findByStoreIdAndStoreStatus(storeId, StoreStatus.ACTIVE)
                .orElseThrow(() -> StoreNotFoundException.byStoreId(storeId));

        if(store.getStoreStatus()!=StoreStatus.ACTIVE)
            throw new StoreNotActiveException(storeId);

       return storeMapper.toStoreSummaryDto(store);
    }
}
