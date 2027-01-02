package com.majid.ecommerce.catalog.repository;

import com.majid.ecommerce.catalog.entity.ProductVariant;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

@Repository
public interface VariantRepository extends CrudRepository<ProductVariant,Long> {

    @Query("""
    select v.sku from ProductVariant v
    where v.storeId = :storeId and v.sku in :skus
    """)
    Set<String> findExistingSkus(@Param("storeId") Long storeId, @Param("skus") Collection<String> skus);

    Optional<ProductVariant> findByVariantIdAndProduct_ProductId(Long variantId, Long productId);


    @Query("""
        select v from ProductVariant v
        join fetch v.product p
        where v.variantId = :variantId
        """)
    Optional<ProductVariant> findVariantWithProduct(
            @Param("variantId") Long variantId
    );



}
