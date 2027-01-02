package com.majid.ecommerce.cart.dto;


import com.majid.ecommerce.cart.entity.CartItem;

import java.time.OffsetDateTime;

public record CartItemResponse(
        Long id,
        Long variantId,
        Long storeId,
        Integer quantity,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static CartItemResponse from(CartItem item) {
        return new CartItemResponse(
                item.getId(),
                item.getVariantId(),
                item.getStoreId(),
                item.getQuantity(),
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }

}