package com.ecommerce.project.service;

import com.ecommerce.project.payload.CategoryDTO;
import com.ecommerce.project.payload.CategoryResponse;


public interface CategoryService {

    CategoryResponse getAllCategory(Integer pageNumber,Integer pageSize,String sortBy,String sortOrder);
    void createCategory(CategoryDTO categoryDTO);
    CategoryDTO deleteCategory(Long category_id);
    String getCategory(Long category_id);
    CategoryDTO updateCategory(CategoryDTO categoryDTO,Long category_id);

}
