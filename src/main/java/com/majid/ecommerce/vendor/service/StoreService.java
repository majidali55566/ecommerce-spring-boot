package com.majid.ecommerce.vendor.service;

import com.majid.ecommerce.common.exceptions.AccessDeniedException;
import com.majid.ecommerce.common.exceptions.ResourceNotFoundException;
import com.majid.ecommerce.common.exceptions.StoreApplicationConflictException;
import com.majid.ecommerce.identity.dto.RoleType;
import com.majid.ecommerce.identity.entity.Role;
import com.majid.ecommerce.identity.entity.User;
import com.majid.ecommerce.identity.repository.RoleRepository;
import com.majid.ecommerce.identity.repository.UserRepository;
import com.majid.ecommerce.vendor.dto.ApplyStoreRequest;
import com.majid.ecommerce.vendor.dto.UpdateStoreRequest;
import com.majid.ecommerce.vendor.dto.VendorResponse;
import com.majid.ecommerce.vendor.dto.StoreStatus;
import com.majid.ecommerce.vendor.entity.Store;
import com.majid.ecommerce.vendor.mapper.StoreMapper;
import com.majid.ecommerce.vendor.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class StoreService {


    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final StoreMapper storeMapper;
    private final RoleRepository roleRepository;


    @Transactional
    public Store applyForStore(ApplyStoreRequest request, Long userId) {
        User user = userRepository.findByIdWithRoles(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        boolean hasCustomerRole = user.getRoles() != null && user.getRoles().stream()
                .anyMatch(r -> RoleType.ROLE_CUSTOMER.name().equals(r.getRoleName()));

        if (!Boolean.TRUE.equals(user.getIsVerified()) || !hasCustomerRole)
            throw new AccessDeniedException("User must be a verified customer to apply.");

        Optional<Store> existingStore = storeRepository.findByUser_UserId(user.getUserId());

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
            store.setUser(user);
            Role role = roleRepository.findByRoleName(RoleType.ROLE_VENDOR.name()).
                    orElseThrow(() -> new ResourceNotFoundException("Role not found"));
            user.getRoles().add(role);
            store.setStoreStatus(StoreStatus.PENDING);
        }
        try {
            Store newStore = storeRepository.saveAndFlush(store);
            return newStore;
        } catch (DataIntegrityViolationException ex) {
            throw translateConstraintViolation(ex);
        }

    }

    @Transactional(readOnly = true)
    public VendorResponse me(Long userId) {
        Store store = storeRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found"));
        return storeMapper.toApplyVendorResponseDto(store);
    }

    @Transactional
    public VendorResponse updateStoreByUserId(UpdateStoreRequest request, Long userId) {
        Store store = storeRepository.findByUser_UserId(userId)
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
