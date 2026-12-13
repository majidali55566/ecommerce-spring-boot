package com.majid.ecommerce.catalog.api;

public interface ProductManagement {
    CreateProductResponse createProduct(CreateProductRequest request,Long storeId);
}
