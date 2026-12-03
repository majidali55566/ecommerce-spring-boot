package com.majid.ecommerce.vendor;


import com.majid.ecommerce.identity.entity.User;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "stores")
public class Store {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long storeId;

    @Column(name = "name",nullable = false)
    private String storeName;

    @Column(name = "business_email",unique = true)
    private String businessEmail;

    @Column(name = "business_phone")
    private String businessPhone;

    @Column(name = "slug",nullable = false,unique = true)
    private String slug;

    @Column(name = "description")
    private String description;

    @Column(name = "logo_url")
    private String storeLogoUrl;

    @Column(name = "status",nullable = false)
    private String storeStatus;

    @Column(name = "commission_rate",nullable = false,precision = 5,scale = 2)
    private BigDecimal commissionRate=new BigDecimal("10.00");

    @Column(name = "created_at",nullable = false)
    private OffsetDateTime createdAt;

    @OneToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "user_id",nullable = false,unique = true)
    private User user;
}
