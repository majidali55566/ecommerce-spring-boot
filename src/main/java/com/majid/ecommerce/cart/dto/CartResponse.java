package com.majid.ecommerce.cart.dto;

import com.majid.ecommerce.cart.entity.Cart;

import java.time.OffsetDateTime;
import java.util.List;

public record CartResponse(
        Long id,
        CartStatus status,
        boolean guestCart,
        int totalItems,
        int distinctItems,
        OffsetDateTime expiresAt,
        OffsetDateTime updatedAt,
        List<CartItemResponse> items
) {
    public static CartResponse from(Cart cart) {
        List<CartItemResponse> itemDtos = cart.getItems().stream()
                .map(CartItemResponse::from)
                .toList();

        int totalQty = itemDtos.stream()
                .mapToInt(CartItemResponse::quantity)
                .sum();

        return new CartResponse(
                cart.getId(),
                cart.getStatus(),
                cart.getUserId() == null,
                totalQty,
                itemDtos.size(),
                cart.getExpiresAt(),
                cart.getUpdatedAt(),
                itemDtos
        );
    }
}