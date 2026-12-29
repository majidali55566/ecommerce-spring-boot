package com.majid.ecommerce.store.service;

import com.majid.ecommerce.store.api.StoreQuery;
import com.majid.ecommerce.store.api.StoreStatus;
import com.majid.ecommerce.store.api.StoreSummary;
import com.majid.ecommerce.store.mapper.StoreMapper;
import com.majid.ecommerce.store.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StoreQueryService implements StoreQuery {
    private final StoreRepository storeRepository;
    private final StoreMapper storeMapper;

    @Override
    public Optional<StoreSummary> getActiveStore(Long storeId) {
        return Optional.ofNullable(storeMapper.toStoreSummayDto(storeRepository.findByStoreIdAndStoreStatus(storeId, StoreStatus.ACTIVE)));
    }
}
