package com.majid.ecommerce.catalog.controller;

import com.majid.ecommerce.catalog.api.ProductDetailsResponse;
import com.majid.ecommerce.catalog.api.ProductSearchFilter;
import com.majid.ecommerce.catalog.api.VendorProductSummaryDto;
import com.majid.ecommerce.catalog.entity.Product;
import com.majid.ecommerce.catalog.mapper.ProductMapper;
import com.majid.ecommerce.catalog.repository.ProductRepository;
import com.majid.ecommerce.catalog.specification.ProductSpecificationBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class PublicProductController {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @GetMapping("/products")
    public ResponseEntity<Page<ProductDetailsResponse>> getPublicProducts(
            @ModelAttribute ProductSearchFilter filter,
            @PageableDefault(size = 20)Pageable pageable
            ){
        Specification<Product> spec= ProductSpecificationBuilder.build(filter);

        Page<ProductDetailsResponse> products = productRepository.findAll(spec,pageable).map(productMapper::toProductDetailsDto);

       return ResponseEntity.ok(products);
    }


}
