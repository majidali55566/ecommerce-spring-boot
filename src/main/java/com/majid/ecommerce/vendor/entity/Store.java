package com.majid.ecommerce.vendor.entity;


import com.majid.ecommerce.catalogAndproduct.entity.BaseAuditableEntity;
import com.majid.ecommerce.identity.entity.User;
import com.majid.ecommerce.vendor.dto.StoreStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Getter
@Setter
@Table(name = "stores")
@ToString(exclude = "user")
public class Store {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long storeId;

    @Column(name = "name", nullable = false)
    private String storeName;

    @Column(name = "business_email", unique = true)
    private String businessEmail;

    @Column(name = "business_phone")
    private String businessPhone;

    @Column(name = "slug",nullable = false,unique = true)
    private String slug;

    @Column(name = "description",columnDefinition = "TEXT")
    private String description;

    @Column(name="logo_url",nullable = false,columnDefinition = "TEXT")
    private String logoUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "status",nullable = false)
    private StoreStatus storeStatus=StoreStatus.PENDING;

    @Column(name = "commission_rate", precision = 5, scale = 2, nullable = false)
    private BigDecimal commissionRate = new BigDecimal("10.00");

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt=OffsetDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id",nullable = false,unique = true)
    private User user;

}
