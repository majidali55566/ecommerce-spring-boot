package com.majid.ecommerce.vendor.dto;

import com.majid.ecommerce.identity.dto.UserDto;

import java.time.OffsetDateTime;


public record VendorResponse(
        Long storeId,
        String storeName,
        String businessEmail,
        String businessPhone,
        String slug,
        String description,
        String logoUrl,
        StoreStatus storeStatus,
        OffsetDateTime createdAt,
        String accessToken,
        UserDto user
) {
}
