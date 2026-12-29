package com.majid.ecommerce.cart.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;

@Entity
@Table(
        name = "cart_items",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_cart_item_variant",
                columnNames = {"cart_id","product_variant_id"}
        )
)
@Setter
@Getter
public class CartItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id",nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "cart_id",nullable = false)
    private Cart cart;

    @Column(name = "product_variant_id",nullable = false)
    private Long variantId;

    @Column(name = "store_id",nullable = false)
    private Long storeId;

    @Column(name = "quantity",nullable = false)
    private Integer quantity;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public void incrementQuantity(int amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Quantity to add must be positive"
            );
        }

        if (quantity > Integer.MAX_VALUE - amount) {
            throw new IllegalArgumentException(
                    "Cart item quantity exceeds the supported limit"
            );
        }

        this.quantity += amount;
    }

}
