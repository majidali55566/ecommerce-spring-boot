package com.majid.ecommerce.catalog.api;

import com.majid.ecommerce.common.storage.api.PresignedPostUpload;

public interface ProductImageManagement {
   ProductImageUploadResponse initiateUpload(Long storeId, InitiateProductImageUploadRequest request);

   void confirmUpload(Long storeId,Long uploadId);
}
