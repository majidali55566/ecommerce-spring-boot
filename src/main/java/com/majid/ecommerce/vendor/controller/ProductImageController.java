package com.majid.ecommerce.vendor.controller;

import com.majid.ecommerce.catalog.api.GenerateProductImageUploadRequest;
import com.majid.ecommerce.catalog.api.ProductImageManagement;
import com.majid.ecommerce.catalog.api.ProductImageUploadResponse;
import com.majid.ecommerce.identity.api.CustomUserPrincipal;
import com.majid.ecommerce.vendor.service.VendorStoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("vendors/products/images")
@RequiredArgsConstructor
public class ProductImageController {

    private final ProductImageManagement imageManagement;
    private final VendorStoreService vendorStoreService;

    @PostMapping("/upload-url")
    public ProductImageUploadResponse generateUploadUrl(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody GenerateProductImageUploadRequest request
    ){
        Long storeId=vendorStoreService.requireActiveStoreId(principal.getUserId());
        return imageManagement.initiateUpload(
                storeId,
                request
        );
    }


}
