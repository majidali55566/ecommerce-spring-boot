package com.majid.ecommerce.catalog.service;

import com.majid.ecommerce.catalog.api.*;
import com.majid.ecommerce.catalog.dto.ProductVariantResponse;
import lombok.RequiredArgsConstructor;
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
    public UpdateProductDetailsResponse updateProductDetails(UpdateProductDetailsResponse.UpdateProductDetailsRequest request, Long storeId, Long productId) {
        return productService.updateProductDetails(request,storeId,productId);
    }

    @Override
    public ProductDetailsResponse getProductDetails(Long productId, Long storeId) {
        return productService.getProduct(productId,storeId);
    }

    @Override
    public List<VendorProductSummaryDto> getVendorProducts(Long storeId,long page,long size) {
        return productService.listVendorProducts(storeId,page,size);
    }

    @Override
    public ProductVariantResponse updateProductVariant(UpdateProductVariantRequest request, Long storeId, Long productId, Long variantId) {
       return   productService.updateProductVariant(request,storeId,productId,variantId);
    }

    @Override
    public ProductVariantResponse getProductVariant(Long storeId, Long productId, Long variantId) {
        return productService.getProductVariant(storeId,productId,variantId);
    }

}
