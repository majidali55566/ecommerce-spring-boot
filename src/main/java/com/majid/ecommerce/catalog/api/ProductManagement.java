package com.majid.ecommerce.catalog.api;

import com.majid.ecommerce.catalog.dto.UpdateProductDetailsRequest;

public interface ProductManagement {
    CreateProductResponse createProduct(CreateProductRequest request,Long storeId);
    UpdateProductDetailsResponse updateProductDetails(UpdateProductDetailsRequest request,Long storeId,Long productId);
}
