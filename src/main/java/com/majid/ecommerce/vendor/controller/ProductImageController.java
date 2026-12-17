package com.majid.ecommerce.vendor.controller;

import com.majid.ecommerce.catalog.api.InitiateProductImageUploadRequest;
import com.majid.ecommerce.catalog.api.ProductImageManagement;
import com.majid.ecommerce.catalog.api.ProductImageUploadResponse;
import com.majid.ecommerce.identity.api.CustomUserPrincipal;
import com.majid.ecommerce.vendor.service.VendorStoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("vendors/products/images")
@RequiredArgsConstructor
public class ProductImageController {

    private final ProductImageManagement imageManagement;
    private final VendorStoreService vendorStoreService;

    @PostMapping("/upload-url")
    public ProductImageUploadResponse generateUploadUrl(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody InitiateProductImageUploadRequest request
    ) {
        Long storeId = vendorStoreService.requireActiveStoreId(principal.getUserId());
        return imageManagement.initiateUpload(
                storeId,
                request
        );
    }

    @PostMapping("/{uploadId}/confirm")
    public ResponseEntity<Void> confirmUpload(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable Long uploadId
    ) {
        Long storeId = vendorStoreService.requireActiveStoreId(
                principal.getUserId()
        );

        imageManagement.confirmUpload(storeId, uploadId);

        log.info("Product image upload confirmed. Upload ID: {}", uploadId);

        return ResponseEntity.noContent().build();
    }


}
