package com.majid.ecommerce.catalog.repository;

import com.majid.ecommerce.catalog.entity.Product;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product,Long> {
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
          SELECT p FROM Product p WHERE p.storeId= :storeId AND p.id= :productId
          """)
    Optional<Product> findWithImagesAndCategory(
            @Param("productId")Long productId
            ,@Param("storeId")Long storeId);
    @EntityGraph(attributePaths = {"productVariants"})
    @Query("""
          SELECT p FROM Product p WHERE p.storeId= :storeId AND p.id= :productId
          """)
    Optional<Product> findWithVariants(
            @Param("productId")Long productId,
            @Param("storeId")Long storeId);


    @EntityGraph(attributePaths = {"category", "productImages"})
    @Query("SELECT p FROM Product p WHERE p.storeId = :storeId")
    List<Product> findVendorProducts(@Param("storeId")Long storeId, Pageable pageable);

}







