package com.majid.ecommerce.catalog.controller;

import com.majid.ecommerce.catalog.api.ProductDetailsResponse;
import com.majid.ecommerce.catalog.api.ProductSearchFilter;
import com.majid.ecommerce.catalog.entity.Product;
import com.majid.ecommerce.catalog.service.PublicCatalogQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class PublicProductController {

    private final PublicCatalogQueryService publicCatalogQueryService;

    @GetMapping("/products")
    public ResponseEntity<Page<ProductDetailsResponse>> getPublicProducts(
            @ModelAttribute ProductSearchFilter filter,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(publicCatalogQueryService.searchProducts(filter, pageable));
    }

    @GetMapping("/products/{productId}")
    public ResponseEntity<ProductDetailsResponse> getPublicProductDetails(
            @PathVariable("productId")Long productId
    ){

       var resonse=publicCatalogQueryService.getPublicProductDetails(productId);
        return   ResponseEntity.ok(resonse);
    }


}
