package com.majid.ecommerce.cart.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateCartItemRequest(
        @NotNull
        Long variantId,

        @NotNull
        @Positive
        Integer quantity
) {
}
