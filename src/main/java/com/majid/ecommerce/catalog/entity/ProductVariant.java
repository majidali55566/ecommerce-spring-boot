package com.majid.ecommerce.catalog.entity;


import com.majid.ecommerce.catalog.dto.VariantStatus;
import com.majid.ecommerce.vendor.entity.Store;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Entity
@Setter
@Getter
@Table(name = "product_variants",
uniqueConstraints = @UniqueConstraint(
        name = "uk_product_variants_store_sku",
        columnNames = {"store_id","sku"}
))
public class ProductVariant extends BaseAuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long variantId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @Column(name = "sku",nullable = false)
    private String sku;

    @Column(name = "price",nullable = false,precision = 12,scale = 2)
    private BigDecimal price;

    @Column(name = "compare_at_price",precision = 12,scale = 2)
    private BigDecimal compareAtPrice;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "attributes",nullable = false,columnDefinition = "jsonb")
    private Map<String,Object> attributes=new HashMap<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private VariantStatus status=VariantStatus.ACTIVE;

}
