package com.majid.ecommerce.catalogAndproduct.entity;


import com.majid.ecommerce.catalogAndproduct.dto.ProductStatus;
import com.majid.ecommerce.vendor.entity.Store;
import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "products")
public class Product extends BaseAuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long productId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id",nullable = false)
    private Store store;

    @ManyToOne(fetch =FetchType.LAZY)
    @JoinColumn(name="category_id")
    private Category category;

    @Column(name = "name",nullable = false)
    private String productName;

    @Column(name = "slug",nullable = false)
    private String productSlug;

    @Column(name = "description",columnDefinition = "TEXT")
    private String description;

    @Column(name = "brand")
    private String brand;

    @Enumerated(EnumType.STRING)
    @Column(name = "status",nullable = false)
    private ProductStatus status=ProductStatus.DRAFT;

}
