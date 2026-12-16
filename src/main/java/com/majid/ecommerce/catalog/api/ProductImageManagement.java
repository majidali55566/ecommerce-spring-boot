package com.majid.ecommerce.catalog.api;

public interface ProductImageManagement {
   ProductImageUploadResponse initiateUpload(Long storeId, GenerateProductImageUploadRequest request);
}
