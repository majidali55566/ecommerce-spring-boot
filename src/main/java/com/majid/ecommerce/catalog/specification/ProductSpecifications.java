package com.majid.ecommerce.catalog.specification;

import com.majid.ecommerce.catalog.dto.ProductStatus;
import com.majid.ecommerce.catalog.dto.VariantStatus;
import com.majid.ecommerce.catalog.entity.Product;
import com.majid.ecommerce.catalog.entity.ProductVariant;
import com.majid.ecommerce.vendor.dto.StoreStatus;
import com.majid.ecommerce.vendor.entity.Store;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ProductSpecifications {

    public static Specification<Product> isPubliclyVisible() {
        return (root, query, cb) -> {
            Subquery<Long> activeStoreIds = query.subquery(Long.class);
            Root<Store> storeRoot = activeStoreIds.from(Store.class);
            activeStoreIds.select(storeRoot.get("storeId"))
                    .where(cb.equal(storeRoot.get("storeStatus"), StoreStatus.ACTIVE));

            return cb.and(
                    cb.equal(root.get("status"), ProductStatus.ACTIVE),
                    root.get("storeId").in(activeStoreIds)
            );
        };
    }

    public static Specification<Product> byStoreId(Long storeId) {
        return (root, query, cb) ->
                storeId == null ? cb.conjunction() : cb.equal(root.get("storeId"), storeId);
    }

    public static Specification<Product> byStoreSlug(String storeSlug) {
        return (root, query, cb) -> {
            if (storeSlug == null || storeSlug.isBlank()) return cb.conjunction();

            Subquery<Long> storeIds = query.subquery(Long.class);
            Root<Store> storeRoot = storeIds.from(Store.class);
            storeIds.select(storeRoot.get("storeId"))
                    .where(cb.equal(storeRoot.get("slug"), storeSlug));

            return root.get("storeId").in(storeIds);
        };
    }

    public static Specification<Product> byCategoryId(Long categoryId) {
        return (root, query, cb) ->
                categoryId == null ? cb.conjunction() : cb.equal(root.get("category").get("id"), categoryId);
    }

    public static Specification<Product> byCategoryName(String categoryName) {
        return (root, query, cb) ->
                categoryName == null ? cb.conjunction() : cb.equal(root.get("category").get("categoryName"), categoryName);
    }

    public static Specification<Product> byCategorySlug(String categorySlug) {
        return (root, query, cb) ->
                categorySlug == null ? cb.conjunction() : cb.equal(root.get("category").get("slug"), categorySlug);
    }

    public static Specification<Product> search(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) return cb.conjunction();
            String pattern = "%" + keyword.toLowerCase().trim() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("productName")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern),
                    cb.like(cb.lower(root.get("brand")), pattern)
            );
        };
    }

    public static Specification<Product> byBrands(List<String> brands) {
        return (root, query, cb) -> {
            if (brands == null || brands.isEmpty()) return cb.conjunction();
            return root.get("brand").in(brands);
        };
    }

    public static Specification<Product> priceBetween(BigDecimal minPrice, BigDecimal maxPrice) {
        return (root, query, cb) -> {
            if (minPrice == null && maxPrice == null) return cb.conjunction();

            Subquery<Long> variant=query.subquery(Long.class);
            Root<ProductVariant> v=variant.from(ProductVariant.class);


            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(v.get("product"), root));
            predicates.add(cb.equal(v.get("status"), VariantStatus.ACTIVE));

            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(v.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(v.get("price"), maxPrice));
            }
            variant.select(v.get("id")).where(predicates.toArray(new Predicate[0]));
            return cb.exists(variant);
        };
    }
}