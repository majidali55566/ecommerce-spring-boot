package com.majid.ecommerce.vendor.controller;


import com.majid.ecommerce.catalog.api.CreateProductRequest;
import com.majid.ecommerce.catalog.api.CreateProductResponse;
import com.majid.ecommerce.catalog.api.ProductManagement;
import com.majid.ecommerce.identity.api.CustomUserPrincipal;
import com.majid.ecommerce.vendor.service.VendorStoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@Slf4j
@RestController()
@RequestMapping("/vendors/products")
@RequiredArgsConstructor
public class VendorProductController {

    private final ProductManagement productManagement;
    private final VendorStoreService vendorStoreService;


    @PostMapping()
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<CreateProductResponse> createProduct(@Valid @RequestBody CreateProductRequest request, @AuthenticationPrincipal CustomUserPrincipal principal) {
        Long activeStoreId = vendorStoreService.requireActiveStoreId(principal.getUserId());
        CreateProductResponse response = productManagement.createProduct(request, activeStoreId);
        return ResponseEntity.ok().body(response);
    }
}
