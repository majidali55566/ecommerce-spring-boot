package com.majid.ecommerce.vendor.repository;

import com.majid.ecommerce.vendor.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StoreRepository extends JpaRepository<Store, Long> {
    Optional<Store> findByUser_UserId(Long userUserId);

    boolean existsBySlug(String slug);

    boolean existsByBusinessEmail(String businessEmail);

    boolean existsBySlugAndStoreIdNot(String slug, Long storeId);

    boolean existsByBusinessEmailAndStoreIdNot(String businessEmail, Long storeId);




}
