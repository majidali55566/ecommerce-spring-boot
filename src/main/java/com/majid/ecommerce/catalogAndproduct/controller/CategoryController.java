package com.majid.ecommerce.catalogAndproduct.controller;


import com.majid.ecommerce.common.exceptions.ResourceNotFoundException;
import com.majid.ecommerce.catalogAndproduct.dto.CategoriesResponse;
import com.majid.ecommerce.catalogAndproduct.dto.CategoryResponse;
import com.majid.ecommerce.catalogAndproduct.entity.Category;
import com.majid.ecommerce.catalogAndproduct.mapper.CategoryMapper;
import com.majid.ecommerce.catalogAndproduct.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;


    @GetMapping()
    public ResponseEntity<List<CategoriesResponse>> getCategories() {
        List<Category> categories = categoryRepository
                .findAllActiveCategories();
        Map<Long, CategoriesResponse> nodeMap = new LinkedHashMap<>();
        categories.forEach(c -> nodeMap.put(c.getCategoryId(), new CategoriesResponse(
                c.getCategoryId(),
                c.getCategoryName(),
                c.getSlug(),
                c.isActive(),
                c.getSortOrder())));

        List<CategoriesResponse> rootCategories = new ArrayList<>();
        for (Category category : categories) {
            CategoriesResponse currentNode = nodeMap.get(category.getCategoryId());
            Category parent = category.getParentCategory();

            if (parent == null) {
                rootCategories.add(currentNode);
            } else {
                CategoriesResponse parentNode = nodeMap.get(parent.getCategoryId());
                if (parentNode != null) {
                    parentNode.children().add(currentNode);
                }
            }
        }
        return ResponseEntity.ok().body(rootCategories);
    }

    @GetMapping("/{slug}")
    public ResponseEntity<CategoryResponse> getCategoryBySlug(@PathVariable(value = "slug")String slug){
       Category response= categoryRepository.findBySlug(slug).orElseThrow(()->
               new ResourceNotFoundException("category with slug not found"));
    return ResponseEntity.ok().body(categoryMapper.toDto(response));
    }

}
