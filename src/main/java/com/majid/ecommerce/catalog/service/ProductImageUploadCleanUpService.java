package com.majid.ecommerce.catalog.service;

import com.majid.ecommerce.catalog.dto.ProductImageUploadStatus;
import com.majid.ecommerce.catalog.entity.ProductImageUpload;
import com.majid.ecommerce.catalog.repository.ProductImageUploadRepository;
import com.majid.ecommerce.common.storage.api.StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductImageUploadCleanUpService {
    private final StorageService storageService;
    private final ImageUploadExpiryService expiryService;

    @Scheduled(
            cron = "${spring.app.cleanup.product-images.cron}",
            zone = "Asia/Karachi"
    )
    public void cleanUpExpireUploads() {
        expiryService.markExpiredUploads();

        List<ProductImageUpload> expiredUploads = expiryService.findExpiredBatch();
        for (ProductImageUpload upload : expiredUploads) {
            try {
                storageService.deleteObject(upload.getObjectKey());
                expiryService.deleteUpload(upload);
                log.info(
                        "Cleaned up expired product image upload: {}",
                        upload.getId()
                );
            } catch (Exception ex) {
                log.error("Failed to clean up expired upload. {}", upload.getId(), ex);
            }
        }
    }

}
