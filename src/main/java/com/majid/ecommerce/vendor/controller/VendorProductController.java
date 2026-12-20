package com.majid.ecommerce.vendor.controller;


import com.majid.ecommerce.catalog.api.*;
import com.majid.ecommerce.catalog.dto.UpdateProductDetailsRequest;
import com.majid.ecommerce.identity.api.CustomUserPrincipal;
import com.majid.ecommerce.vendor.service.VendorStoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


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

    @GetMapping
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<Void> getAllProducts(

    ){

    }

    @PutMapping("/{productId}")
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<UpdateProductDetailsResponse> updateProductDetails(
            @Valid @RequestBody UpdateProductDetailsRequest request,
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable("productId")Long productId
            ){
        Long activeStoreId=vendorStoreService.requireActiveStoreId(principal.getUserId());
       UpdateProductDetailsResponse response= productManagement.updateProductDetails(request,activeStoreId,productId);
       return ResponseEntity.ok(response);
    }

    @GetMapping("/{productId}")
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<ProductDetailsResponse> getVendorProductById(@AuthenticationPrincipal CustomUserPrincipal principal,
                                                                       @PathVariable("productId")Long productId){
        Long activeStoreId= vendorStoreService.requireActiveStoreId(principal.getUserId());
       var productDetailsResponse= productManagement.getProductDetails(productId,activeStoreId);
       log.info("product {}",productDetailsResponse);
       return ResponseEntity.ok().body(productDetailsResponse);
    }


}
