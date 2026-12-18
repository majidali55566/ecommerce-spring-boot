package com.majid.ecommerce.catalog.repository;

import com.majid.ecommerce.catalog.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product,Long> {
    Optional<Product> findByProductIdAndStoreId(Long productId, Long storeId);

    boolean existsByProductSlugAndStoreId(String productSlug, Long storeId);

    @Query("""
        select count(p) > 0 from Product p
        where p.productSlug = : slug and p.storeId = : storeId and p.productId <> : productId
"""
    )
    boolean isSlugTakenByOtherProduct(
            @Param("slug") String slug,
            @Param("storeId") Long storeId,
            @Param("productId") Long productId
    );}
