package com.majid.ecommerce.catalog.entity;


import com.majid.ecommerce.catalog.dto.ProductStatus;
import com.majid.ecommerce.vendor.entity.Store;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "products",uniqueConstraints = @UniqueConstraint(
        name = "uk_products_store_slug",
        columnNames = {"store_id","slug"}
))


public class Product extends BaseAuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long productId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id",nullable = false)
    private Store store;

    @ManyToOne(fetch =FetchType.LAZY)
    @JoinColumn(name="category_id",nullable = false)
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

    @OneToMany(mappedBy = "product",cascade = CascadeType.ALL,orphanRemoval = true)
    private List<ProductImage> productImages=new ArrayList<>();

    @OneToMany(mappedBy = "product",cascade = {CascadeType.PERSIST,CascadeType.MERGE})
    private List<ProductVariant> productVariants=new ArrayList<>();


    public void addVariant(ProductVariant productVariant){
        productVariants.add(productVariant);
        productVariant.setProduct(this);
    }

    public void addImage(ProductImage image){
        productImages.add(image);
        image.setProduct(this);
    }
}
