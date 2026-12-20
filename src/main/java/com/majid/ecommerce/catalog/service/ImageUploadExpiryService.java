package com.majid.ecommerce.catalog.service;

import com.majid.ecommerce.catalog.dto.ProductImageUploadStatus;
import com.majid.ecommerce.catalog.entity.ProductImageUpload;
import com.majid.ecommerce.catalog.repository.ProductImageUploadRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ImageUploadExpiryService {
        private final ProductImageUploadRepository uploadRepository;

    @Transactional
    public void markExpiredUploads(){
        int count =uploadRepository.markExpiredUploads(
                ProductImageUploadStatus.EXPIRED,
                ProductImageUploadStatus.PENDING_UPLOAD,
                OffsetDateTime.now());
        if(count>0){
            log.info("Marked {} product image upload as expired",count);
        }
    }

    @Transactional
    public void deleteUpload(ProductImageUpload upload) {
        uploadRepository.delete(upload);
    }

    @Transactional(readOnly = true)
    public List<ProductImageUpload> findExpiredBatch() {
        return uploadRepository.findTop100ByStatusOrderByExpiresAtAsc(
                ProductImageUploadStatus.EXPIRED
        );
    }

}
