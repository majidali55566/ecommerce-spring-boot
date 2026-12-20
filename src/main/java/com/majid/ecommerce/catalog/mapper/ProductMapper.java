package com.majid.ecommerce.catalog.mapper;


import com.majid.ecommerce.catalog.api.CreateProductResponse;
import com.majid.ecommerce.catalog.api.ProductDetailsResponse;
import com.majid.ecommerce.catalog.api.UpdateProductDetailsResponse;
import com.majid.ecommerce.catalog.api.VendorProductSummaryDto;
import com.majid.ecommerce.catalog.dto.ProductImageResponse;
import com.majid.ecommerce.catalog.entity.Product;
import com.majid.ecommerce.catalog.entity.ProductImage;
import com.majid.ecommerce.catalog.service.ProductImageUrlResolver;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.beans.factory.annotation.Autowired;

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

        public abstract VendorProductSummaryDto to

}
