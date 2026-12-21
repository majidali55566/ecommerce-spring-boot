package com.majid.ecommerce.catalog.service;

import com.majid.ecommerce.catalog.api.*;
import com.majid.ecommerce.catalog.dto.UpdateProductDetailsRequest;
import com.majid.ecommerce.catalog.entity.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


import java.util.List;


@RequiredArgsConstructor
@Service
public class CatalogProductManagement implements ProductManagement {
    private final ProductService productService;
    @Override
    public CreateProductResponse createProduct(CreateProductRequest request, Long storeId) {
        return productService.createProduct(request,storeId);
    }

    @Override
    public UpdateProductDetailsResponse updateProductDetails(UpdateProductDetailsRequest request, Long storeId, Long productId) {
        return productService.updateProductDetails(request,storeId,productId);
    }

    @Override
    public ProductDetailsResponse getProductDetails(Long productId, Long storeId) {
        return productService.getProduct(productId,storeId);
    }

    @Override
    public List<VendorProductSummaryDto> getVendorProducts(Long storeId, Pageable pageable) {
        return productService.getVendorProducts(storeId,pageable);
    }

}
