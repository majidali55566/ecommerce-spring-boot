package com.majid.ecommerce.catalog.api;

import com.majid.ecommerce.catalog.dto.ProductVariantResponse;

import java.util.List;


public interface ProductManagement {
    CreateProductResponse createProduct(CreateProductRequest request,Long storeId);
    UpdateProductDetailsResponse updateProductDetails(UpdateProductDetailsResponse.UpdateProductDetailsRequest request, Long storeId, Long productId);
    ProductDetailsResponse getProductDetails(Long productId, Long storeId);
    List<VendorProductSummaryDto> getVendorProducts(Long storeId,long page,long size);
    ProductVariantResponse updateProductVariant(UpdateProductVariantRequest request, Long storeId, Long productId, Long variantId);
    ProductVariantResponse getProductVariant(Long storeId,Long productId,Long variantId);
}
