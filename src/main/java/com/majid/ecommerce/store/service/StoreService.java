package com.majid.ecommerce.store.service;

import com.majid.ecommerce.common.exceptions.ResourceNotFoundException;
import com.majid.ecommerce.common.exceptions.StoreApplicationConflictException;
import com.majid.ecommerce.identity.api.IdentityUserApi;
import com.majid.ecommerce.identity.api.RoleType;
import com.majid.ecommerce.identity.api.UserIdentity;
import com.majid.ecommerce.store.api.StoreManagement;
import com.majid.ecommerce.store.api.StoreStatus;
import com.majid.ecommerce.store.entity.Store;
import com.majid.ecommerce.store.mapper.StoreMapper;
import com.majid.ecommerce.store.repository.StoreRepository;
import com.majid.ecommerce.store.api.ApplyStoreRequest;
import com.majid.ecommerce.store.api.VendorResponse;
import com.majid.ecommerce.store.api.UpdateStoreRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StoreService implements StoreManagement {
    private final StoreRepository storeRepository;
    private final IdentityUserApi userIdentityApi;
    private final StoreMapper storeMapper;



    @Override
    @Transactional
    public VendorResponse applyForStore(ApplyStoreRequest request, Long userId) {
        UserIdentity user= userIdentityApi.getUserIdentity(userId);
        boolean hasCustomerRole = user.roles() != null && user.roles().contains(RoleType.ROLE_CUSTOMER.name());


        if (!user.isVerified() || !hasCustomerRole)
            throw new AccessDeniedException("User must be a verified customer to apply.");

        Optional<Store> existingStore = storeRepository.findByUserId(user.userId());

        String normalizedSlug = request.slug().trim().toLowerCase();

        Store store;
        if (existingStore.isPresent()) {
            store = existingStore.get();
            switch (store.getStoreStatus()) {
                case PENDING -> throw new StoreApplicationConflictException(
                        "You already have a store application pending review.");
                case ACTIVE -> throw new StoreApplicationConflictException(
                        "You already own an active store.");
                case SUSPENDED -> throw new AccessDeniedException(
                        "Your store is suspended. Please contact support.");
                case REJECTED -> {
                    if (storeRepository.existsBySlugAndStoreIdNot(normalizedSlug, store.getStoreId()))
                        throw new StoreApplicationConflictException("Slug already exists");
                    if (storeRepository.existsByBusinessEmailAndStoreIdNot(request.businessEmail(), store.getStoreId())) {
                        throw new StoreApplicationConflictException("Business email already exists");
                    }
                    storeMapper.updateEntity(request, store);
                    store.setSlug(normalizedSlug);
                    store.setStoreStatus(StoreStatus.PENDING);
                }
            }
        } else {
            if (storeRepository.existsBySlug(normalizedSlug)) {
                throw new StoreApplicationConflictException("Slug already exists");
            }
            if (request.businessEmail() != null && storeRepository.existsByBusinessEmail(request.businessEmail())) {
                throw new StoreApplicationConflictException("Business email already exists");
            }
            store = storeMapper.toEntity(request);
            store.setSlug(normalizedSlug);
            store.setUserId(user.userId());
            store.setStoreStatus(StoreStatus.PENDING);
        }
        try {
            Store newStore = storeRepository.saveAndFlush(store);

            return storeMapper.toApplyVendorResponseDto(store);
        } catch (DataIntegrityViolationException ex) {
            throw translateConstraintViolation(ex);
        }

    }

    @Override
    @Transactional
    public VendorResponse updateStore(UpdateStoreRequest request, Long userId) {
        Store store = storeRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found"));

        if (store.getStoreStatus() != StoreStatus.APPROVED
                && store.getStoreStatus() != StoreStatus.ACTIVE) {
            throw new AccessDeniedException(
                    "Cannot update store while status is " + store.getStoreStatus()
            );
        }

        String normalizedSlug = null;
        if (request.slug() != null) {
            normalizedSlug = request.slug().trim().toLowerCase();
            if (storeRepository.existsBySlugAndStoreIdNot(normalizedSlug, store.getStoreId())) {
                throw new StoreApplicationConflictException("Slug already exists");
            }
        }

        if (request.businessEmail() != null &&
                storeRepository.existsByBusinessEmailAndStoreIdNot(request.businessEmail(), store.getStoreId())) {
            throw new StoreApplicationConflictException("Business email already exists");
        }
        storeMapper.updateStoreFromDto(request, store);
        if(normalizedSlug !=null)
            store.setSlug(normalizedSlug);
        try {
            Store updatedStore = storeRepository.saveAndFlush(store);

            return storeMapper.toApplyVendorResponseDto(updatedStore);
        } catch (DataIntegrityViolationException ex) {
            throw translateConstraintViolation(ex);
        }
    }


    @Override
    @Transactional(readOnly = true)
    public VendorResponse me(Long userId) {
        Store store = storeRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found"));
        return storeMapper.toApplyVendorResponseDto(store);
    }

    @Override
    public Long requireActiveStoreId(Long userId){
        Store store = storeRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found for given user"));
        if (store.getStoreStatus() != StoreStatus.ACTIVE) {
            throw new AccessDeniedException("Cannot manage products while store is not active");
        }
        return store.getStoreId();
    }

    @Override
    public boolean isStoreActive(Long storeId) {
        return storeRepository.existsByStoreIdAndStoreStatus(
                storeId,
                StoreStatus.ACTIVE
        );
    }



    private StoreApplicationConflictException translateConstraintViolation(DataIntegrityViolationException ex) {
        String message = ex.getMostSpecificCause().getMessage();
        if (message != null) {
            String lower = message.toLowerCase();
            if (lower.contains("uk_store_slug"))
                return new StoreApplicationConflictException("Slug already exists");
            if (lower.contains("uk_stores_business_email"))
                return new StoreApplicationConflictException("Business email already exists.");

        }
        return new StoreApplicationConflictException("You already have a store application");
    }

}
