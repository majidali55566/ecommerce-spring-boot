package com.majid.ecommerce.store.repository;

import com.majid.ecommerce.store.api.StoreStatus;
import com.majid.ecommerce.store.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
public interface StoreRepository extends JpaRepository<Store, Long> {
    Optional<Store> findByUserId(Long userUserId);

    boolean existsBySlug(String slug);

    boolean existsByBusinessEmail(String businessEmail);

    boolean existsBySlugAndStoreIdNot(String slug, Long storeId);

    boolean existsByBusinessEmailAndStoreIdNot(String businessEmail, Long storeId);


    @Query("select s.storeId from Store s where s.storeStatus = :status")
    Set<Long> findActiveStoreIds(@Param("status") StoreStatus status);

    @Query("select s.storeId from Store s where s.storeStatus = :status and s.slug = :slug")
    Optional<Long> findActiveStoreId(@Param("status") StoreStatus status, @Param("slug") String slug);

    Optional<Store> findByStoreIdAndStoreStatus(Long storeId, StoreStatus storeStatus);


}
