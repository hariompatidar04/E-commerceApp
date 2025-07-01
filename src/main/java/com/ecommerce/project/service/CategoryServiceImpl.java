package com.ecommerce.project.service;

import com.ecommerce.project.exception.ApiException;
import com.ecommerce.project.exception.ResourceNotFoundException;
import com.ecommerce.project.model.Category;
import com.ecommerce.project.payload.CategoryDTO;
import com.ecommerce.project.payload.CategoryResponse;
import com.ecommerce.project.repositories.CategoryRepo;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl  implements CategoryService {

    @Autowired
    CategoryRepo categoryRepo;


    @Autowired
    private ModelMapper modelMapper;


//    //Get All objects of Category Before Applying DTO
//    @Override
//    public List<Category> getAllCategory() {
//        List<Category> categories=categoryRepo.findAll();
//        if(categoryRepo.findAll().isEmpty()){
//            throw new ApiException("No Category could be found");
//        }
//    return categories;
//    }

    //Get All objects of Category After Applying DTO
    @Override
    public CategoryResponse getAllCategory(Integer pageNumber,Integer pageSize,String sortBy,String sortOrder) {
        Sort sortByOrOrder =sortOrder.equalsIgnoreCase("asc")?
                Sort.by(sortBy).ascending():Sort.by(sortBy).descending();

        Pageable pageDetail= PageRequest.of(pageNumber,pageSize,sortByOrOrder);
        Page<Category> categoryPage=categoryRepo.findAll(pageDetail);
        List<Category> categories=categoryPage.getContent();

        if(categoryRepo.findAll().isEmpty()){
            throw new ApiException("No Category could be found");
        }
            List<CategoryDTO> categoryDTOS=categories.stream()
                    .map(category -> modelMapper.map(category,CategoryDTO.class))
                    .toList();

            CategoryResponse categoryResponse=new CategoryResponse();
            categoryResponse.setContent(categoryDTOS);

            categoryResponse.setPageNumber(categoryPage.getNumber());
            categoryResponse.setPageSize(categoryPage.getSize());
            categoryResponse.setTotalPages(categoryPage.getTotalPages());
            categoryResponse.setTotalElements(categoryPage.getTotalElements());
            categoryResponse.setLastPage(categoryPage.isLast());
            return categoryResponse;
    }
    //create Category Object Before Applying DTO
//    @Override
//    public void createCategory(Category category) {
//        Category savedCategory = categoryRepo.findByCategoryName(category.getCategoryName());
//        if(savedCategory != null) {
//            throw new ApiException("Category already exists");
//        }
//        categoryRepo.save(category);
//    }

    //create Category Object After Applying DTO
    @Override
    public void createCategory( CategoryDTO categoryDTO) {
        Category savedCategory=categoryRepo.findByCategoryName(categoryDTO.getCategoryName());
        if(savedCategory!=null){
            throw new ApiException("Category already exists");
        }
        Category category=modelMapper.map(categoryDTO,Category.class);
        categoryRepo.save(category);
    }

//    //delete Category object from list using category_id BEFORE DTO
//    @Override
//    public String deleteCategory(Long category_id) {
//              Category savedCategory=categoryRepo.findById(category_id)
//                      .orElseThrow(()->new ResourceNotFoundException("Category","categoryId", category_id));
//              categoryRepo.delete(savedCategory);
//             return "Category with category_id "+category_id+" deleted successfully";
//    }

    //delete Category object from list using category_id AFTER DTO
    @Override
    public CategoryDTO deleteCategory(Long category_id) {
        Category savedCategory=categoryRepo.findById(category_id)
                .orElseThrow(()->new ResourceNotFoundException("Category","categoryId", category_id));
        categoryRepo.delete(savedCategory);
        return modelMapper.map(savedCategory,CategoryDTO.class);
    }



    @Override
    public String getCategory(Long category_id) {
        Category savedCategory=
                categoryRepo.findById(category_id)
                        .orElseThrow(()->new ResourceNotFoundException("Category","categoryId", category_id));

        return "[ category_id: "+category_id+" category_name: "+savedCategory.getCategoryName()+" ]";
    }

//    //update category object using category id before implementing dto
//    @Override
//    public Category updateCategory(Category category,Long category_id) {
//
//        Category savedCategory=categoryRepo.findById(category_id)
//                .orElseThrow(()->new ResourceNotFoundException("Category","categoryId", category_id));
//        savedCategory.setCategoryId(category_id);
//        savedCategory.setCategoryName(category.getCategoryName());
//
//
//        Category savedCategory1 = categoryRepo.findByCategoryName(savedCategory.getCategoryName());
//        if(savedCategory1 != null) {
//            throw new ApiException("Category already exists");
//        }
//        savedCategory= categoryRepo.save(savedCategory);
//        return savedCategory;
//
//    }

    //    //update category object using category id after implementing dto


    @Override
    public CategoryDTO updateCategory(CategoryDTO categoryDTO,Long category_id) {
        //categoryDTO data

        Category savedCategory=categoryRepo.findById(category_id).orElseThrow(()->new ResourceNotFoundException("Category","categoryId", category_id));
        modelMapper.map(categoryDTO,Category.class);
        savedCategory.setCategoryId(category_id);
        savedCategory.setCategoryName(categoryDTO.getCategoryName());
        if(categoryRepo.findByCategoryName(categoryDTO.getCategoryName())!=null){
            throw new ApiException("Category already exists");
        }
        categoryRepo.save(savedCategory);
        return modelMapper.map(savedCategory,CategoryDTO.class);
    }


}
