package com.majid.ecommerce.catalog.service;

import com.majid.ecommerce.catalog.api.CreateProductRequest;
import com.majid.ecommerce.catalog.api.CreateProductResponse;
import com.majid.ecommerce.catalog.dto.*;
import com.majid.ecommerce.catalog.entity.*;
import com.majid.ecommerce.catalog.mapper.ProductMapper;
import com.majid.ecommerce.catalog.repository.*;
import com.majid.ecommerce.common.exceptions.DuplicateResourceException;
import com.majid.ecommerce.common.exceptions.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductMapper productMapper;
    private final CategoryRepository categoryRepository;
    private final VariantRepository variantRepository;
    private final ProductRepository productRepository;
    private final ProductImageUploadService imageUploadService;
    private final ProductImageRepository productImageRepository;
    private final ProductImageUploadRepository productImageUploadRepository;


    @Transactional
    public CreateProductResponse createProduct(CreateProductRequest request, Long storeId) {
        Category category = getValidCategory(request.categoryId());
        String normalizedSlug = request.productSlug().trim().toLowerCase();


        if (productRepository.existsByProductSlugAndStoreId(normalizedSlug, storeId)) {
            throw new DuplicateResourceException("Slug with another product already exists.");
        }

        List<ProductImageRequest> imageRequests = request.productImages() == null ? List.of() : request.productImages();
        validateDisplayOrder(imageRequests);

        List<ProductVariantRequest> variantRequests = request.productVariants() == null ? List.of() : request.productVariants();

        validateVariants(storeId, variantRequests);

        Product product = new Product();
        product.setCategory(category);
        product.setProductName(request.productName());
        product.setProductSlug(normalizedSlug);
        product.setDescription(request.description());
        product.setBrand(request.brand());
        product.setStoreId(storeId);
        product.setStatus(ProductStatus.DRAFT);

        if (!imageRequests.isEmpty()) {
            List<Long> uploadIds = imageRequests.stream()
                    .map(ProductImageRequest::uploadId).toList();

            Map<Long, ProductImageUpload> uploadsById = imageUploadService.claimForProduct(storeId, uploadIds)
                    .stream()
                    .collect(Collectors.toMap(ProductImageUpload::getId, u -> u));


            imageRequests.forEach(img -> {
                ProductImageUpload upload = uploadsById.get(img.uploadId());
                ProductImage newImage = new ProductImage();
                newImage.setObjectKey(upload.getObjectKey());
                newImage.setDisplayOrder(img.displayOrder());
                product.addImage(newImage);
            });
        }


        for (ProductVariantRequest v : variantRequests) {
            var newVariant = new ProductVariant();
            newVariant.setStoreId(storeId);
            newVariant.setProduct(product);
            newVariant.setSku(normalizeSku(v.sku()));
            newVariant.setPrice(v.price());
            newVariant.setCompareAtPrice(v.compareAtPrice());
            newVariant.setStatus(VariantStatus.ACTIVE);
            newVariant.setAttributes(v.attributes());
            product.addVariant(newVariant);
        }

        var savedProduct = productRepository.save(product);
        return productMapper.toDto(savedProduct);
    }


    @Transactional
    public void updateProductDetails(UpdateProductDetailsRequest request,
                                     Long storeId, Long productId) {

        Product existingProduct = productRepository
                .findByProductIdAndStoreId(productId, storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        List<ProductImageRequest> imageRequests = request.productImages() == null ? List.of() : request.productImages();

        Product productToUpdate = existingProduct;
        OffsetDateTime now = OffsetDateTime.now();

        boolean isCategoryChanged = request.categoryId() != null && !request.categoryId().equals(existingProduct.getCategory().getCategoryId()) ;
        if (isCategoryChanged) {
            if (existingProduct.getStatus() == ProductStatus.DRAFT || existingProduct.getStatus() == ProductStatus.INACTIVE || existingProduct.getStatus() == ProductStatus.REJECTED) {
                Category category = getValidCategory(request.categoryId());
                productToUpdate.setCategory(category);
            }else {
                throw new IllegalStateException("Can not update category");
            }
        }
        boolean isSlugChanged = request.productSlug() != null && !request.productSlug().equals(existingProduct.getProductSlug());
        if (isSlugChanged && existingProduct.getStatus() == ProductStatus.DRAFT) {
            String normalizedSlug = request.productSlug().trim().toLowerCase();

            if (productRepository.existsByProductSlugAndStoreIdNot(normalizedSlug, storeId)) {
                throw new DuplicateResourceException("Slug with another product already exists.");
            }
            productToUpdate.setProductSlug(normalizedSlug);
        }
        if (!imageRequests.isEmpty()) {
            List<ProductImage> existingImages = productImageRepository.findByProduct_ProductId(productId);
            List<Long> uploadIds = imageRequests.stream().map(ProductImageRequest::uploadId).toList();

            List<ProductImageUpload> existingUploads = productImageUploadRepository.findExistingUploads(storeId, uploadIds);
            if (!existingUploads.isEmpty()) {
                existingUploads.forEach(u -> {
                    if (u.getStatus() != ProductImageUploadStatus.UPLOADED) {
                        throw new IllegalArgumentException(
                                "Image must be uploaded and confirmed before attaching"
                        );
                    }
                    if (!u.getExpiresAt().isAfter(now)) {
                        throw new IllegalArgumentException(
                                "Image upload has expired"
                        );
                    }

                });
               List<ProductImageUpload> newUploads= existingUploads.stream().filter(u->u.getStatus()==ProductImageUploadStatus.UPLOADED).toList();
               List<ProductImageUpload> existingUploadsToDelete=
            }
            imageRequests.stream().filter(ir -> ir.)


        }
        //product.setProductImages(request.productImages());


    }


    private void validateDisplayOrder(List<ProductImageRequest> images) {
        Set<Integer> seen = new HashSet<>();
        for (ProductImageRequest image : images) {
            if (!seen.add(image.displayOrder())) {
                throw new IllegalArgumentException("Duplicate image display order: " + image.displayOrder());
            }
        }
    }

    private void validateVariants(Long storeId, List<ProductVariantRequest> variantRequests) {
        if (variantRequests.isEmpty()) return;

        Set<String> skus = new HashSet<>();
        for (ProductVariantRequest variantRequest : variantRequests) {
            if (!skus.add(normalizeSku(variantRequest.sku()))) {
                throw new DuplicateResourceException("Duplicate SKU in request: " + normalizeSku(variantRequest.sku()));
            }
        }
        Set<String> taken = variantRepository.findExistingSkus(storeId, skus);
        if (!taken.isEmpty()) {
            throw new DuplicateResourceException("SKU already exists " + taken);
        }
    }

    private static String normalizeSku(String sku) {
        return sku.trim().toLowerCase();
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
