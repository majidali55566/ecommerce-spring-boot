package com.majid.ecommerce.catalog.service;

import com.majid.ecommerce.catalog.api.CreateProductRequest;
import com.majid.ecommerce.catalog.api.CreateProductResponse;
import com.majid.ecommerce.catalog.api.ProductManagement;
import com.majid.ecommerce.catalog.api.UpdateProductDetailsResponse;
import com.majid.ecommerce.catalog.dto.UpdateProductDetailsRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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
}
