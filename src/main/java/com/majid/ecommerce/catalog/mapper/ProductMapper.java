package com.majid.ecommerce.catalog.mapper;


import com.majid.ecommerce.catalog.api.*;
import com.majid.ecommerce.catalog.dto.ProductImageResponse;
import com.majid.ecommerce.catalog.api.ProductVariantResponse;
import com.majid.ecommerce.catalog.entity.Product;
import com.majid.ecommerce.catalog.entity.ProductImage;
import com.majid.ecommerce.catalog.entity.ProductVariant;
import com.majid.ecommerce.catalog.service.ProductImageUrlResolver;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Mapper(componentModel = "spring")
public abstract class ProductMapper {
        @Autowired
        ProductImageUrlResolver imageUrlResolver;

        @Mapping(target = "productImages", source = "productImages")
        public abstract CreateProductResponse toDto(Product product);

        @Mapping(target = "url", expression = "java(imageUrlResolver.resolve(image.getObjectKey()))")
        public abstract ProductImageResponse toImageDto(ProductImage image);

        @Mapping(target = "productImages", source = "productImages")
        public abstract UpdateProductDetailsResponse toUpdateDto(Product product);

        public abstract ProductDetailsResponse toProductDetailsDto(Product product);

        @Mapping(target = "productVariants", source = "productVariants")
        public abstract ProductDetailsResponse toPublicProductDetailsResponse(
                Product product,
                List<ProductVariant> productVariants
        );
        public abstract ProductVariantResponse toVariantDto(ProductVariant variant);

        @Mapping(target = "productId",source = "product.productId")
        @Mapping(target = "productName",source = "product.productName")
        public abstract PurchasableVariant toPurchasableVariantDto(ProductVariant variant);


}
