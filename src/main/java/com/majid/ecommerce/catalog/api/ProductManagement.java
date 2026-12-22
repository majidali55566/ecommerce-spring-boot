package com.majid.ecommerce.catalog.api;

import com.majid.ecommerce.catalog.dto.UpdateProductDetailsRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;


public interface ProductManagement {
    CreateProductResponse createProduct(CreateProductRequest request,Long storeId);
    UpdateProductDetailsResponse updateProductDetails(UpdateProductDetailsRequest request,Long storeId,Long productId);
    ProductDetailsResponse getProductDetails(Long productId, Long storeId);
    List<VendorProductSummaryDto> getVendorProducts(Long storeId,long page,long size);
}
