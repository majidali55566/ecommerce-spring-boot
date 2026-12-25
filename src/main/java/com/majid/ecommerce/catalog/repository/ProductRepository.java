package com.majid.ecommerce.catalog.repository;

import com.majid.ecommerce.catalog.api.VendorProductSummaryDto;
import com.majid.ecommerce.catalog.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product,Long>, JpaSpecificationExecutor<Product> {
    Optional<Product> findByProductIdAndStoreId(Long productId, Long storeId);

    boolean existsByProductSlugAndStoreId(String productSlug, Long storeId);

    @Query("""
        select count(p) > 0 from Product p
        where p.productSlug = :slug and p.storeId = :storeId and p.productId <> :productId
"""
    )
    boolean isSlugTakenByOtherProduct(
            @Param("slug") String slug,
            @Param("storeId") Long storeId,
            @Param("productId") Long productId
    );
    @EntityGraph(attributePaths = {"category","productImages"})
    @Query("""
          SELECT p FROM Product p WHERE p.storeId= :storeId AND p.productId= :productId
          """)
    Optional<Product> findWithImagesAndCategory(
            @Param("productId")Long productId
            ,@Param("storeId")Long storeId);
    @EntityGraph(attributePaths = {"productVariants"})
    @Query("""
          SELECT p FROM Product p WHERE p.storeId= :storeId AND p.productId= :productId
          """)
    Optional<Product> findWithVariants(
            @Param("productId")Long productId,
            @Param("storeId")Long storeId);

    @Query(value = """
        SELECT p.id FROM products p
        WHERE p.store_id = :storeId
        ORDER BY p.created_at, p.id
        LIMIT :limit OFFSET :offset
        """, nativeQuery = true)
    List<Long> findPageIds(@Param("storeId") Long storeId,
                           @Param("limit") long limit,
                           @Param("offset") long offset);

    @Query(value = """
        SELECT p.id           AS "productId",
               p.name         AS "productName",
               p.slug         AS "productSlug",
               p.status       AS "status",
               p.created_at   AS "createdAt",
               c.name         AS "categoryName",
               img.object_key AS "coverImageKey"
        FROM products p
        JOIN categories c ON c.id = p.category_id
        LEFT JOIN LATERAL (
            SELECT pi.object_key
            FROM product_images pi
            WHERE pi.product_id = p.id
            ORDER BY pi.display_order, pi.id
            LIMIT 1
        ) img ON true
        WHERE p.id IN (:ids)
        """, nativeQuery = true)
    List<VendorProductSummaryDto> findSummaries(@Param("ids") List<Long> ids);

    @Query("""
        select distinct p from Product p
        left join fetch p.productImages
        where p.productId in :ids
        """)
    List<Product> findWithImagesByIdIn(@Param("ids") Collection<Long> ids);

    @Query("""
        select distinct p from Product p
        left join fetch p.category
        left join fetch p.productVariants
        where p.productId in :ids
        """)
    List<Product> findWithCategoryAndVariantsByIdIn(@Param("ids") Collection<Long> ids);

    @EntityGraph(attributePaths = {"category", "productImages"})
    @Query("""
    SELECT p FROM Product p
    WHERE p.productId = :productId
      AND p.status = 'ACTIVE'
""")
    Optional<Product> findPublicWithImagesAndCategory(@Param("productId") Long productId);

    @EntityGraph(attributePaths = {"productVariants"})
    @Query("""
    SELECT p FROM Product p
    WHERE p.productId = :productId
      AND p.status = 'ACTIVE'
""")
    Optional<Product> findPublicWithVariants(@Param("productId") Long productId);

}







