package com.majid.ecommerce.vendor.controller;


import com.majid.ecommerce.catalog.dto.CreateProductRequest;
import com.majid.ecommerce.catalog.dto.ProductCreateResponse;
import com.majid.ecommerce.catalog.service.ProductService;
import com.majid.ecommerce.common.entity.CustomUserPrincipal;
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

    private final ProductService productService;


    @PostMapping()
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<ProductCreateResponse> createProduct(@Valid @RequestBody CreateProductRequest request, @AuthenticationPrincipal CustomUserPrincipal principal){

      ProductCreateResponse response= productService.createProduct(request,principal.getUserId());

        return ResponseEntity.ok().body(response);
    }
}
