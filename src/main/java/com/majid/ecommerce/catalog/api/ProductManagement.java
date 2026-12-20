package com.majid.ecommerce.catalog.api;

import com.majid.ecommerce.catalog.dto.UpdateProductDetailsRequest;
import com.majid.ecommerce.catalog.entity.Product;

import java.util.Optional;

public interface ProductManagement {
    CreateProductResponse createProduct(CreateProductRequest request,Long storeId);
    UpdateProductDetailsResponse updateProductDetails(UpdateProductDetailsRequest request,Long storeId,Long productId);
    ProductDetailsResponse getProductDetails(Long productId, Long storeId);

}
