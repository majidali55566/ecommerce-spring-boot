package com.majid.ecommerce.catalog.mapper;


import com.majid.ecommerce.catalog.dto.ProductCreateResponse;
import com.majid.ecommerce.catalog.entity.Product;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductMapper {
        ProductCreateResponse toDto(Product product);
}
