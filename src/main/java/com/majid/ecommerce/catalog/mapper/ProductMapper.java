package com.majid.ecommerce.catalog.mapper;


import com.majid.ecommerce.catalog.api.CreateProductResponse;
import com.majid.ecommerce.catalog.entity.Product;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductMapper {
        CreateProductResponse toDto(Product product);
}
