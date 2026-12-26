package com.majid.ecommerce.store.service;

import com.majid.ecommerce.store.api.StoreDirectory;
import com.majid.ecommerce.store.api.StoreStatus;
import com.majid.ecommerce.store.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class StoreDirectoryImpl implements StoreDirectory {
    private final StoreRepository storeRepository;

    @Override
    @Transactional(readOnly = true)
    public Set<Long> activeStoreIds() {
        return storeRepository.findActiveStoreIds(StoreStatus.ACTIVE);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Long> findActiveStoreIdBySlug(String slug) {
        return storeRepository.findActiveStoreId(StoreStatus.ACTIVE,slug);
    }
}
