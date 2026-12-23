package com.majid.ecommerce.catalog.api;


public interface ProductImageManagement {
   ProductImageUploadResponse initiateUpload(Long storeId, InitiateProductImageUploadRequest request);

   void confirmUpload(Long storeId,Long uploadId);
}
