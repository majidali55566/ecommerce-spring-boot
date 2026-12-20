package com.majid.ecommerce.catalog.repository;

import com.majid.ecommerce.catalog.dto.ProductImageUploadStatus;
import com.majid.ecommerce.catalog.entity.ProductImageUpload;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;

@Repository
public interface ProductImageUploadRepository extends JpaRepository<ProductImageUpload,Long> {

    @Modifying
    @Query("""
    UPDATE ProductImageUpload p 
    SET p.status= :expiredStatus 
    WHERE p.status= :pendingStatus
    AND p.expiresAt <= :now
""")
    int markExpiredUploads(@Param("expiredStatus")ProductImageUploadStatus expiredStatus,
                           @Param("pendingStatus")ProductImageUploadStatus pendingStatus,
                           @Param("now")OffsetDateTime now);

    @Transactional
    @Modifying(flushAutomatically = true)
    @Query("""
        UPDATE ProductImageUpload u
        SET u.status = com.majid.ecommerce.catalog.dto.ProductImageUploadStatus.UPLOADED,
            u.fileSize = :fileSize
        WHERE u.id = :uploadId
          AND u.storeId = :storeId
          AND u.status = com.majid.ecommerce.catalog.dto.ProductImageUploadStatus.PENDING_UPLOAD
          AND u.expiresAt > :now
        """)
        int markUploaded(@Param("uploadId") Long uploadId,
                         @Param("storeId") Long storeId,
                         @Param("fileSize") Long fileSize,
                         @Param("now") OffsetDateTime now);



        @Transactional(propagation = Propagation.MANDATORY)
        @Modifying(flushAutomatically = true)
        @Query("""
        UPDATE ProductImageUpload u
        SET u.status = com.majid.ecommerce.catalog.dto.ProductImageUploadStatus.ATTACHED
        WHERE u.id IN :uploadIds
          AND u.storeId = :storeId
          AND u.status = com.majid.ecommerce.catalog.dto.ProductImageUploadStatus.UPLOADED
          AND u.expiresAt > :now
        """)
        int markAttached(@Param("uploadIds") Collection<Long> uploadIds,
                         @Param("storeId") Long storeId,
                         @Param("now") OffsetDateTime now);

        List<ProductImageUpload> findTop100ByStatusOrderByExpiresAtAsc(
                ProductImageUploadStatus status
        );
}
