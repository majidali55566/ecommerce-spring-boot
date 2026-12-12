package com.majid.ecommerce.catalog.service;

import com.majid.ecommerce.catalog.dto.CreateProductRequest;
import com.majid.ecommerce.catalog.dto.ProductCreateResponse;
import com.majid.ecommerce.catalog.dto.ProductStatus;
import com.majid.ecommerce.catalog.dto.VariantStatus;
import com.majid.ecommerce.catalog.entity.Category;
import com.majid.ecommerce.catalog.entity.Product;
import com.majid.ecommerce.catalog.entity.ProductImage;
import com.majid.ecommerce.catalog.entity.ProductVariant;
import com.majid.ecommerce.catalog.mapper.ProductMapper;
import com.majid.ecommerce.catalog.repository.CategoryRepository;
import com.majid.ecommerce.catalog.repository.ProductRepository;
import com.majid.ecommerce.catalog.repository.VariantRepository;
import com.majid.ecommerce.common.exceptions.DuplicateResourceException;
import com.majid.ecommerce.common.exceptions.ResourceNotFoundException;
import com.majid.ecommerce.vendor.dto.StoreStatus;
import com.majid.ecommerce.vendor.entity.Store;
import com.majid.ecommerce.vendor.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final StoreRepository storeRepository;
    private final ProductMapper productMapper;
    private final CategoryRepository categoryRepository;
    private final VariantRepository variantRepository;
    private final ProductRepository productRepository;

    @Transactional
    public ProductCreateResponse createProduct(CreateProductRequest request, Long userId) {
        Store store = storeRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found for given user"));

        if (!store.getStoreStatus().equals(StoreStatus.ACTIVE))
            throw new AccessDeniedException("Can not manage products while store is not active");

       Category category= categoryRepository.findByCategoryIdw(request.categoryId())
                .orElseThrow(()->new ResourceNotFoundException("category not found"));


        if (!categoryRepository.existsById(request.categoryId())) {
            throw new ResourceNotFoundException("Category not found");
        }
        Category categoryref = categoryRepository.getReferenceById(request.categoryId());

        String normalizedSlug = request.productSlug().trim().toLowerCase();
        if (productRepository.existsByProductSlugAndStore_StoreId(normalizedSlug, store.getStoreId())) {
            throw new DuplicateResourceException("Slug with another product already exists.");
        }

        Product product = new Product();
        product.setCategory(categoryref);
        product.setProductName(request.productName());
        product.setProductSlug(normalizedSlug);
        product.setDescription(request.description());
        product.setBrand(request.brand());
        product.setStore(store);
        product.setStatus(ProductStatus.DRAFT);

        if (request.productImages() != null) {
            Set<Integer> seenOrders = new HashSet<>();
            request.productImages().forEach(img -> {
                if (!seenOrders.add(img.displayOrder())) {
                    throw new IllegalArgumentException("Duplicate image display order: " + img.displayOrder());
                }
                ProductImage newImage = new ProductImage();
                newImage.setImageUrl(img.imageUrl().trim());
                newImage.setDisplayOrder(img.displayOrder());
                product.addImage(newImage);
            });
        }



        if (request.productVariants() != null) {
            Set<String> skus=request.productVariants().stream()
                    .map(v->v.sku().trim()).collect(Collectors.toSet());
            if(skus.size()!=request.productVariants().size())
                throw new DuplicateResourceException("Duplicate SKU in request");

            Set<String> taken=variantRepository.findExistingSkus(store.getStoreId(),skus);
            if (!taken.isEmpty()) {
                throw new DuplicateResourceException("SKU already exists: " + taken);
            }

            Set<String> seenSkus = new HashSet<>();
            request.productVariants().forEach(v -> {
                String normalizedSku = v.sku().trim();
                if (!seenSkus.add(normalizedSku)) {
                    throw new DuplicateResourceException("Duplicate SKU in request: " + normalizedSku);
                }
                var newVariant = new ProductVariant();
                newVariant.setStore(store);
                newVariant.setProduct(product);
                newVariant.setSku(normalizedSku);
                newVariant.setPrice(v.price());
                newVariant.setCompareAtPrice(v.compareAtPrice());
                newVariant.setStatus(VariantStatus.ACTIVE);
                newVariant.setAttributes(v.attributes());
                product.addVariant(newVariant);

            });
        }

      var savedProduct=  productRepository.save(product);

        return  productMapper.toDto(savedProduct);

    }
}
