package com.majid.ecommerce.catalog.service;


import com.majid.ecommerce.catalog.api.GenerateProductImageUploadRequest;
import com.majid.ecommerce.catalog.api.ProductImageManagement;
import com.majid.ecommerce.common.storage.api.StorageService;
import com.majid.ecommerce.common.storage.api.UploadUrlResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductImageUploadService implements ProductImageManagement {
    private final StorageService storageService;

    private static final Map<String, String> EXTENSIONS = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/webp", "webp"
    );

    @Override
    public UploadUrlResponse generateUploadUrl(Long storeId, GenerateProductImageUploadRequest request) {
        String extension = EXTENSIONS.get(request.contentType());

        if (extension == null) {
            throw new IllegalStateException("Unsupported image type");

        }
        String objectKey = "stores/" + storeId
                + "/products/images/"
                + UUID.randomUUID()
                + "." + extension;

        return storageService.generateUploadUrl(objectKey, request.contentType());

    }

}
