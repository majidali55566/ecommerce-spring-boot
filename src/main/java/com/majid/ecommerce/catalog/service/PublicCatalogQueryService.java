package com.majid.ecommerce.catalog.service;

import com.majid.ecommerce.catalog.api.ProductDetailsResponse;
import com.majid.ecommerce.catalog.api.ProductSearchFilter;
import com.majid.ecommerce.catalog.dto.ProductStatus;
import com.majid.ecommerce.catalog.entity.Product;
import com.majid.ecommerce.catalog.mapper.ProductMapper;
import com.majid.ecommerce.catalog.repository.ProductRepository;
import com.majid.ecommerce.catalog.specification.ProductSpecificationBuilder;
import com.majid.ecommerce.common.exceptions.ResourceNotFoundException;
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
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PublicCatalogQueryService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final EntityManager entityManager;

    @Transactional(readOnly = true)
    public Page<ProductDetailsResponse> searchProducts(ProductSearchFilter filter, Pageable pageable) {
        Specification<Product> spec = ProductSpecificationBuilder.build(filter);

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
    public ProductDetailsResponse getPublicProductDetails(Long productId){
       Product product= productRepository.findPublicWithImagesAndCategory(productId)
                .orElseThrow(()->new ResourceNotFoundException("Product not found"));

        productRepository.findPublicWithVariants(productId)
                .orElseThrow(()->new ResourceNotFoundException("Product not found"));

        return productMapper.toProductDetailsDto(product);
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
}