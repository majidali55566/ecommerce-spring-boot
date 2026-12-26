package com.majid.ecommerce.catalog.specification;

import com.majid.ecommerce.catalog.api.ProductSearchFilter;
import com.majid.ecommerce.catalog.entity.Product;
import org.springframework.data.jpa.domain.Specification;

import java.util.Set;

public class ProductSpecificationBuilder {
    public static Specification<Product> build(ProductSearchFilter filter, Set<Long> visibleStores) {
        Specification<Product> spec = ProductSpecifications.isActive()
                .and(ProductSpecifications.inStores(visibleStores));

        if (filter == null) return spec;

        spec = spec.and(ProductSpecifications.byStoreId(filter.storeId()))
                .and(ProductSpecifications.byCategoryId(filter.categoryId()))
                .and(ProductSpecifications.byCategorySlug(filter.categorySlug()))
                .and(ProductSpecifications.byCategoryName(filter.categoryName()))
                .and(ProductSpecifications.search(filter.search()))
                .and(ProductSpecifications.byBrands(filter.brands()))
                .and(ProductSpecifications.priceBetween(filter.minPrice(), filter.maxPrice()));
        return spec;
    }
}
