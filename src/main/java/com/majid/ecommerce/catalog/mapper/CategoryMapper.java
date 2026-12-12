package com.majid.ecommerce.catalog.mapper;

import com.majid.ecommerce.catalog.dto.CategoryResponse;
import com.majid.ecommerce.catalog.entity.Category;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface CategoryMapper {
    CategoryResponse toDto(Category category);
}
