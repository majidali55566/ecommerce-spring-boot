package com.majid.ecommerce.catalog.repository;

import com.majid.ecommerce.catalog.entity.ProductImageUpload;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProductImageUploadRepository extends JpaRepository<ProductImageUpload,Long> {
        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("""
        select u from ProductImageUpload u where u.id IN :uploadIds
"""
        )
    List<ProductImageUpload> findAllByIdForUpdate(@Param("uploadIds")Collection<Long> uploadIds);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT u
        FROM ProductImageUpload u
        WHERE u.id = :uploadId
        """)
    Optional<ProductImageUpload> findByIdForUpdate(
            @Param("uploadId") Long uploadId
    );

}
