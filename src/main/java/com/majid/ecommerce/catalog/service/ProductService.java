package com.majid.ecommerce.catalog.service;

import com.majid.ecommerce.catalog.api.*;
import com.majid.ecommerce.catalog.dto.*;
import com.majid.ecommerce.catalog.entity.*;
import com.majid.ecommerce.catalog.mapper.ProductMapper;
import com.majid.ecommerce.catalog.repository.*;
import com.majid.ecommerce.common.exceptions.DuplicateResourceException;
import com.majid.ecommerce.common.exceptions.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductMapper productMapper;
    private final CategoryRepository categoryRepository;
    private final VariantRepository variantRepository;
    private final ProductRepository productRepository;
    private final ProductImageUploadService imageUploadService;
    private final ProductImageUrlResolver imageUrlResolver;


    @Transactional
    public CreateProductResponse createProduct(CreateProductRequest request, Long storeId) {
        Category category = getValidCategory(request.categoryId());
        String normalizedSlug = request.productSlug().trim().toLowerCase();


        if (productRepository.existsByProductSlugAndStoreId(normalizedSlug, storeId)) {
            throw new DuplicateResourceException("Slug with another product already exists.");
        }

        List<ProductImageCreateRequest> imageRequests = request.productImages() == null ? List.of() : request.productImages();
        validateDisplayOrder(imageRequests.stream().map(ProductImageCreateRequest::displayOrder).toList());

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
                    .map(ProductImageCreateRequest::uploadId).toList();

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


        for (ProductVariantRequest variant : variantRequests) {
            var newVariant = new ProductVariant();
            newVariant.setStoreId(storeId);
            newVariant.setProduct(product);
            newVariant.setSku(normalizeSku(variant.sku()));
            newVariant.setPrice(variant.price());
            newVariant.setCompareAtPrice(variant.compareAtPrice());
            newVariant.setStatus(VariantStatus.ACTIVE);
            newVariant.setAttributes(normalizeAttributes(variant.attributes()));
            product.addVariant(newVariant);
        }


        var savedProduct = productRepository.save(product);
        return productMapper.toDto(savedProduct);
    }


    @Transactional
    public UpdateProductDetailsResponse updateProductDetails(UpdateProductDetailsResponse.UpdateProductDetailsRequest request, Long storeId, Long productId) {

        Product existingProduct = productRepository
                .findByProductIdAndStoreId(productId, storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        List<ProductImageUpdateRequest> imageRequests = request.productImages() == null ? List.of() : request.productImages();

        validateDisplayOrder(imageRequests.stream().map(ProductImageUpdateRequest::displayOrder).toList());


        boolean isCategoryChanged = request.categoryId() != null && !request.categoryId().equals(existingProduct.getCategory().getCategoryId());
        if (isCategoryChanged) {
            if (existingProduct.getStatus() == ProductStatus.DRAFT || existingProduct.getStatus() == ProductStatus.INACTIVE || existingProduct.getStatus() == ProductStatus.REJECTED) {
                Category category = getValidCategory(request.categoryId());
                existingProduct.setCategory(category);
            } else {
                throw new IllegalArgumentException("Can not update category");
            }
        }
        boolean isSlugChanged = request.productSlug() != null && !request.productSlug().equals(existingProduct.getProductSlug());
        if (isSlugChanged && existingProduct.getStatus() == ProductStatus.DRAFT) {
            String normalizedSlug = request.productSlug().trim().toLowerCase();

            if (productRepository.isSlugTakenByOtherProduct(normalizedSlug, storeId, productId)) {
                throw new DuplicateResourceException("Slug with another product already exists.");
            }
            existingProduct.setProductSlug(normalizedSlug);
        }
        if(request.productName()!=null){
            existingProduct.setProductName(request.productName());
        }
        if(request.description()!=null){
            existingProduct.setDescription(request.description());
        }
        if(request.brand()!=null){
            existingProduct.setBrand(request.brand());
        }

        if (request.productImages() != null) {
            syncImages(existingProduct, storeId, request.productImages());
        }
        Product savedProduct = productRepository.saveAndFlush(existingProduct);
        return productMapper.toUpdateDto(savedProduct);

    }

    @Transactional(readOnly = true)
    public ProductDetailsResponse getProduct(Long productId, Long storeId){
        Product product=productRepository.findWithImagesAndCategory(productId,storeId)
                .orElseThrow(()->new ResourceNotFoundException("Product not found"));
        productRepository.findWithVariants(productId,storeId);
        return productMapper.toProductDetailsDto(product);
    }

    @Transactional(readOnly = true)
    public List<VendorProductSummaryDto> listVendorProducts(Long storeId,long page,long size) {
        List<Long> ids=productRepository.findPageIds(storeId,size,page * size);
        if(ids.isEmpty()){
            return List.of();
        }
        Map<Long,VendorProductSummaryDto> byIds=productRepository.findSummaries(ids)
                .stream()
                .collect(Collectors.toMap(VendorProductSummaryDto::productId,
                        u-> new VendorProductSummaryDto(
                                u.productId(),
                                u.productName(),
                                u.productSlug(),
                                u.status(),
                                u.createdAt(),
                                u.categoryName(),
                                imageUrlResolver.resolve(u.coverImageKey()))
                ));


       return ids.stream()
               .map(byIds::get)
               .filter(Objects::nonNull)
                .toList();
    }

    @Transactional
    public ProductVariantResponse updateProductVariant(UpdateProductVariantRequest request, Long storeId, Long productId, Long variantId) {
        productRepository.findByProductIdAndStoreId(productId,storeId).orElseThrow(()->
                new ResourceNotFoundException("Product not found"));

       ProductVariant variant= variantRepository.findByVariantIdAndProduct_ProductId(variantId,productId)
                .orElseThrow(()->
                    new ResourceNotFoundException("variant not found"));

       if(request.sku()!=null && !request.sku().isBlank()){
          String sku= normalizeSku(request.sku());
          Set<String> taken= variantRepository.findExistingSkus(storeId,Set.of(sku));
           if(!taken.isEmpty()){
               throw  new DuplicateResourceException("Sku already exists "+taken);
           }
           variant.setSku(sku);
       }
       BigDecimal effectivePrice=request.price()!=null ? request.price() : variant.getPrice();
       BigDecimal effectiveCompareAt=request.compareAtPrice()!=null ? request.compareAtPrice() : variant.getCompareAtPrice();

       if(effectivePrice!=null && effectiveCompareAt!=null && effectiveCompareAt.compareTo(effectivePrice) < 0){
           throw new IllegalArgumentException("CompareAt price can not be less than price");
       }
       if(request.price()!=null)
           variant.setPrice(request.price());

        if(request.compareAtPrice()!=null)
            variant.setCompareAtPrice(request.compareAtPrice());


       if(request.attributes()!=null &&  !request.attributes().isEmpty()){
           var normalizedRequestAttributes=normalizeAttributes(request.attributes());
           variant.setAttributes(normalizedRequestAttributes);
       }
       ProductVariant updatedVariant= variantRepository.save(variant);

     return  productMapper.toVariantDto(updatedVariant);

    }

    @Transactional(readOnly = true)
    public ProductVariantResponse getProductVariant(Long storeId,Long productId,Long variantId){
        productRepository.findByProductIdAndStoreId(productId,storeId).orElseThrow(()->
                new ResourceNotFoundException("Product not found"));

        ProductVariant variant= variantRepository.findByVariantIdAndProduct_ProductId(variantId,productId)
                .orElseThrow(()->
                        new ResourceNotFoundException("variant not found"));

        return  productMapper.toVariantDto(variant);
    }




    private void syncImages(Product product, Long storeId, List<ProductImageUpdateRequest> requests) {
        validateDisplayOrder(requests.stream().map(ProductImageUpdateRequest::displayOrder).toList());

        for (ProductImageUpdateRequest r : requests) {
            if (r.imageId() != null && r.uploadId() != null) {
                throw new IllegalArgumentException("Provide either imageId or uploadId, not both");
            }
            if (r.imageId() == null && r.uploadId() == null) {
                throw new IllegalArgumentException("Each image needs an imageId or an uploadId");
            }
        }

        Map<Long, ProductImage> existingById = product.getProductImages().stream()
                .collect(Collectors.toMap(ProductImage::getImageId, i -> i));

        Set<Long> keptIds = requests.stream()
                .map(ProductImageUpdateRequest::imageId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        for (Long id : keptIds) {
            if (!existingById.containsKey(id)) {
                throw new IllegalArgumentException("Image " + id + " does not belong to this product");
            }
        }

        product.getProductImages().removeIf(img -> !keptIds.contains(img.getImageId()));

        for (ProductImageUpdateRequest r : requests) {
            if (r.imageId() != null) {
                existingById.get(r.imageId()).setDisplayOrder(r.displayOrder());
            }
        }

        List<ProductImageUpdateRequest> newImages = requests.stream()
                .filter(r -> r.imageId() == null)
                .toList();
        attachNewImages(product, storeId, newImages.stream()
                .map(r -> new ProductImageCreateRequest(r.uploadId(), r.displayOrder()))
                .toList());
    }





    private void attachNewImages(Product product, Long storeId, List<ProductImageCreateRequest> requests) {
        if (requests.isEmpty()) return;
        List<Long> uploadIds = requests.stream().map(ProductImageCreateRequest::uploadId).toList();
        Map<Long, ProductImageUpload> uploadsById = imageUploadService.claimForProduct(storeId, uploadIds)
                .stream()
                .collect(Collectors.toMap(ProductImageUpload::getId, u -> u));

        for (ProductImageCreateRequest r : requests) {
            ProductImage image = new ProductImage();
            image.setObjectKey(uploadsById.get(r.uploadId()).getObjectKey());
            image.setDisplayOrder(r.displayOrder());
            product.addImage(image);
        }
    }

    private void validateDisplayOrder(List<Integer> displayOrders) {
        Set<Integer> seen = new HashSet<>();
        for (Integer order : displayOrders) {
            if (order == null) {
                throw new IllegalArgumentException("Image display order cannot be null");
            }
            if (!seen.add(order)) {
                throw new IllegalArgumentException("Duplicate image display order: " + order);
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

    private Map<String,String> normalizeAttributes(Map<String,String> rawAttributes){
        if (rawAttributes == null || rawAttributes.isEmpty()) {
            return new HashMap<>();
        }

        Map<String,String> normalized=new HashMap<>();
        for(Map.Entry<String,String> entry: rawAttributes.entrySet()){
            String rawKey = entry.getKey();
            String rawValue = entry.getValue();

            if (rawKey == null || rawValue == null) {
                throw new IllegalArgumentException("Attribute key and value must not be null");
            }

            String cleanKey = rawKey.trim().toLowerCase(Locale.ROOT);
            String cleanValue = rawValue.trim().toLowerCase(Locale.ROOT);

            if(cleanKey.isEmpty() || cleanValue.isEmpty()){
                throw new IllegalArgumentException("Attribute key and value must not be blank");
            }
            if(normalized.put(cleanKey,cleanValue)!=null){
                throw new IllegalArgumentException("Duplicate attribute key found: " + cleanKey);
            }
        }
        return  normalized;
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


