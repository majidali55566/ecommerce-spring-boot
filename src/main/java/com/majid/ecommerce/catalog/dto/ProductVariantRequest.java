package com.majid.ecommerce.catalog.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Map;

public record ProductVariantRequest(
        @NotBlank(message = "SKU is required")
        @Size(min = 3, max = 64, message = "SKU must be between 3 and 64 characters")
        @Pattern(
                regexp = "^[a-zA-Z0-9_-]+$",
                message = "SKU can only contain letters, numbers, hyphens, and underscores"
        )
        String sku,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than zero")
        @Digits(integer = 10, fraction = 2,message  = "Price can have up to 10 integer digits and 2 decimal places")
        BigDecimal price,

        @DecimalMin(value = "0.01", message = "Compare-at price must be greater than zero")
        @Digits(integer = 10, fraction = 2, message = "Compare-at price can have up to 10 integer digits and 2 decimal places")
        BigDecimal compareAtPrice,

        Map<String, String> attributes
) {
        @AssertTrue(message = "compareAt price must be greater than selling price")
        public boolean  isComparePriceValid(){
                if (price == null || compareAtPrice == null) {
                        return true;
                }
                return compareAtPrice.compareTo(price) > 0;

        }
}
