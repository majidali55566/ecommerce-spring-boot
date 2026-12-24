package com.majid.ecommerce.catalog.specification;

import com.majid.ecommerce.catalog.api.ProductSearchFilter;
import com.majid.ecommerce.catalog.entity.Product;
import org.springframework.data.jpa.domain.Specification;

public class ProductSpecificationBuilder {
    public static Specification<Product> build(ProductSearchFilter filter) {
        Specification<Product> spec = ProductSpecifications.isPubliclyVisible();

        if (filter == null) return spec;

        spec = spec.and(ProductSpecifications.byStoreId(filter.storeId()))
                .and(ProductSpecifications.byStoreSlug(filter.storeSlug()))
                .and(ProductSpecifications.byCategoryId(filter.categoryId()))
                .and(ProductSpecifications.byCategorySlug(filter.categorySlug()))
                .and(ProductSpecifications.byCategoryName(filter.categoryName()))
                .and(ProductSpecifications.search(filter.keyword()))
                .and(ProductSpecifications.byBrands(filter.brands()))
                .and(ProductSpecifications.priceBetween(filter.minPrice(), filter.maxPrice()));

        return spec;
    }
}
