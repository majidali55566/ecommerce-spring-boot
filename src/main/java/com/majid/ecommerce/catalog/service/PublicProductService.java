package com.majid.ecommerce.catalog.service;

import com.majid.ecommerce.catalog.api.ProductDetailsResponse;
import com.majid.ecommerce.catalog.api.ProductSearchFilter;
import com.majid.ecommerce.catalog.dto.VariantStatus;
import com.majid.ecommerce.catalog.entity.Product;
import com.majid.ecommerce.catalog.entity.ProductVariant;
import com.majid.ecommerce.catalog.mapper.ProductMapper;
import com.majid.ecommerce.catalog.repository.ProductRepository;
import com.majid.ecommerce.catalog.specification.ProductSpecificationBuilder;
import com.majid.ecommerce.common.exceptions.ResourceNotFoundException;
import com.majid.ecommerce.store.api.StoreDirectory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.query.QueryUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PublicProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final EntityManager entityManager;
    private final StoreDirectory stores;

    @Transactional(readOnly = true)
    public Page<ProductDetailsResponse> searchProducts(ProductSearchFilter filter, Pageable pageable) {
        Specification<Product> spec = ProductSpecificationBuilder.build(filter,resolveVisibleStores(filter));

        List<Long> ids = findPageIds(spec, pageable);
        long total = productRepository.count(spec);

        if(ids.isEmpty()){
            return new PageImpl<>(List.of(),pageable,total);
        }

        List<Product> products = productRepository.findWithCategoryAndVariantsByIdIn(ids);
        productRepository.findWithImagesByIdIn(ids);

        Map<Long, Product> byId = products.stream()
                .collect(Collectors.toMap(Product::getProductId, Function.identity()));

        List<ProductDetailsResponse> content = ids.stream()
                .map(byId::get)
                .map(productMapper::toProductDetailsDto)
                .toList();

        return new PageImpl<>(content, pageable, total);



    }

    @Transactional(readOnly = true)
    public ProductDetailsResponse getPublicProductDetails(Long productId) {
        Product product = productRepository.findPublicWithImagesAndCategory(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        productRepository.findPublicWithVariants(productId);

        List<ProductVariant> activeVariants = product.getProductVariants().stream()
                .filter(v -> v.getStatus() == VariantStatus.ACTIVE)
                .toList();

        if (activeVariants.isEmpty()) {
            throw new ResourceNotFoundException("No active variant found");
        }
        return productMapper.toPublicProductDetailsResponse(product, activeVariants);
    }

    private List<Long> findPageIds(Specification<Product> spec, Pageable pageable){
        CriteriaBuilder cb=entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> cq=cb.createQuery(Long.class);
        Root<Product> root=cq.from(Product.class);

        cq.select(root.get("id"));

        Predicate where=spec.toPredicate(root,cq,cb);
        if(where!=null){
            cq.where(where);
        }
        List<Order> orders = new ArrayList<>(QueryUtils.toOrders(pageable.getSort(), root, cb));
        orders.add(cb.asc(root.get("id")));
        cq.orderBy(orders);

        TypedQuery<Long> query = entityManager.createQuery(cq);
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());
        return query.getResultList();
    }
    private Set<Long> resolveVisibleStores(ProductSearchFilter filter) {
        String slug = filter == null ? null : filter.storeSlug();
        if (slug == null || slug.isBlank()) {
            return stores.activeStoreIds();
        }
        return stores.findActiveStoreIdBySlug(slug)
                .map(id -> Set.of(id))
                .orElse(Set.of());
    }
}