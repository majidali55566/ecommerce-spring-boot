package com.majid.ecommerce.catalog.api;

import com.majid.ecommerce.common.storage.api.UploadUrlResponse;

public interface ProductImageManagement {
   UploadUrlResponse generateUploadUrl(Long storeId,GenerateProductImageUploadRequest request);
}
