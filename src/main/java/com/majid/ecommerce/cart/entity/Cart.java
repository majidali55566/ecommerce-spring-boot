package com.majid.ecommerce.cart.entity;


import com.majid.ecommerce.cart.dto.CartStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Entity
@Table(name = "carts")
@Getter
@Setter
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id",nullable = false)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "guest_token", length = 64)
    private String guestToken;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> items = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private CartStatus status = CartStatus.ACTIVE;

    @Column(name = "expires_at")
    private OffsetDateTime expiresAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public void addOrIncrementItem(Long variantId,Long storeId, int quantity) {

        if (variantId == null) {
            throw new IllegalArgumentException("Variant ID is required");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        findItemByVariantId(variantId)
                .ifPresentOrElse(
                        item -> item.incrementQuantity(quantity),
                        () -> {
                            CartItem item = new CartItem();
                            item.setVariantId(variantId);
                            item.setQuantity(quantity);
                            item.setStoreId(storeId);
                            addItem(item);
                        }
                );
    }

    public Optional<CartItem> findItemByVariantId(Long variantId) {
        return items.stream()
                .filter(item -> item.getVariantId().equals(variantId))
                .findFirst();
    }
    public void addItem(CartItem item) {
        items.add(item);
        item.setCart(this);
    }
    public void removeItem(CartItem item) {
        items.remove(item);
        item.setCart(null);
    }

    public void clearItems() {
        items.clear();
    }

    public boolean isActive() {
        return status == CartStatus.ACTIVE;
    }

    public boolean isExpired() {
        return expiresAt != null &&
                !expiresAt.isAfter(OffsetDateTime.now());
    }

}
