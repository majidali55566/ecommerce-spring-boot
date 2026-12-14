package com.majid.ecommerce.catalog.service;

import com.majid.ecommerce.catalog.api.CreateProductRequest;
import com.majid.ecommerce.catalog.api.CreateProductResponse;
import com.majid.ecommerce.catalog.dto.ProductStatus;
import com.majid.ecommerce.catalog.dto.UpdateProductDetailsRequest;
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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductMapper productMapper;
    private final CategoryRepository categoryRepository;
    private final VariantRepository variantRepository;
    private final ProductRepository productRepository;


    @Transactional
    public CreateProductResponse createProduct(CreateProductRequest request, Long storeId) {

        Category category = getValidCategory(request.categoryId());


        String normalizedSlug = request.productSlug().trim().toLowerCase();
        if (productRepository.existsByProductSlugAndStoreId(normalizedSlug, storeId)) {
            throw new DuplicateResourceException("Slug with another product already exists.");
        }

        Product product = new Product();
        product.setCategory(category);
        product.setProductName(request.productName());
        product.setProductSlug(normalizedSlug);
        product.setDescription(request.description());
        product.setBrand(request.brand());
        product.setStoreId(storeId);
        product.setStatus(ProductStatus.DRAFT);

        if (request.productImages() != null && !request.productImages().isEmpty()) {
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


        if (request.productVariants() != null && !request.productVariants().isEmpty()) {
            Set<String> skus = request.productVariants().stream()
                    .map(v -> v.sku().trim()
                            .toLowerCase()).collect(Collectors.toSet());
            if (skus.size() != request.productVariants().size())
                throw new DuplicateResourceException("Duplicate SKU in request");

            Set<String> taken = variantRepository.findExistingSkus(storeId, skus);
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
                newVariant.setStoreId(storeId);
                newVariant.setProduct(product);
                newVariant.setSku(normalizedSku);
                newVariant.setPrice(v.price());
                newVariant.setCompareAtPrice(v.compareAtPrice());
                newVariant.setStatus(VariantStatus.ACTIVE);
                newVariant.setAttributes(v.attributes());
                product.addVariant(newVariant);
            });
        }

        var savedProduct = productRepository.save(product);

        return productMapper.toDto(savedProduct);

    }

    public void updateProductDetails(UpdateProductDetailsRequest request,
                                     Long storeId, Long productId) {

        Product product = productRepository
                .findByProductIdAndStoreId(productId, storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        Product productToUpdate=new Product();

            boolean isCategoryChanged= request.categoryId() !=null && request.categoryId()!=product.getCategory().getCategoryId();
            if(isCategoryChanged) {
                if (product.getStatus() == ProductStatus.DRAFT || product.getStatus() == ProductStatus.INACTIVE || product.getStatus()==ProductStatus.REJECTED) {
                    Category category = getValidCategory(request.categoryId());
                    product.setCategory(category);
                }
            }else {
                throw new IllegalStateException("Can not update category");
            }
            boolean isSlugChanged=request.productSlug()!= null && !request.productSlug().equals(product.getProductSlug());
            if(isSlugChanged && product.getStatus()==ProductStatus.DRAFT) {
                String normalizedSlug = request.productSlug().trim().toLowerCase();

                if (productRepository.existsByProductSlugAndStoreIdNot(normalizedSlug, storeId)) {
                    throw new DuplicateResourceException("Slug with another product already exists.");
                }
                productToUpdate.setProductSlug(normalizedSlug);
            }
            if(request.productImages()!=null && !request.productImages().isEmpty()) {


            }
            product.setProductImages(request.productImages());


        }





    }

    private Category getValidCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("category not found"));

        if (!category.getChildren().isEmpty()) {
            throw new IllegalArgumentException("Category must be a leaf category");
        }
        return category;
    }
}
