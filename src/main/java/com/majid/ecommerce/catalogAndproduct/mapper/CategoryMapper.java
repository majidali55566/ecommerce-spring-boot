package com.majid.ecommerce.catalogAndproduct.mapper;

import com.majid.ecommerce.catalogAndproduct.dto.CategoryResponse;
import com.majid.ecommerce.catalogAndproduct.entity.Category;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface CategoryMapper {
    CategoryResponse toDto(Category category);
}
