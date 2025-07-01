package com.ecommerce.project.controller;

import com.ecommerce.project.configuration.AppConst;
import com.ecommerce.project.payload.CategoryDTO;
import com.ecommerce.project.payload.CategoryResponse;
import com.ecommerce.project.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api")
public class CategoryController {

    private CategoryService categoryService;
    @Autowired
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }


    @RequestMapping(value = "/public/categories", method = RequestMethod.GET)
    public ResponseEntity<CategoryResponse> getAllCategory(@RequestParam(name = "pageNumber",defaultValue = AppConst.Page_Number,required = false) Integer pageNumber,@RequestParam(name = "pageSize",defaultValue = AppConst.Page_Size,required = false) Integer pageSize
    ,@RequestParam(name ="sortBy" ,defaultValue =  AppConst.SORT_CATEGORIES_BY,required = false ) String sortBy,@RequestParam(name="sortOrder",defaultValue = AppConst.SORT_ORDER,required = false) String sortOrder
    ) {
        CategoryResponse categoryResponse = categoryService.getAllCategory(pageNumber,pageSize,sortBy,sortOrder);
        return  ResponseEntity.status(HttpStatus.OK).body(categoryResponse);
    }

@RequestMapping(value = "/admin/public/categories", method = RequestMethod.POST)
public ResponseEntity<String> createCategory(@Valid @RequestBody CategoryDTO categoryDTO) {
//        @Valid  - it validate the input request from requestBody and check it meets the condition with the model or not if not then show exception
    categoryService.createCategory(categoryDTO);
    return new ResponseEntity<>("Category created Successfully", HttpStatus.CREATED);

}


    @RequestMapping(value = "/admin/public/categories/{category_id}",method = RequestMethod.DELETE)
    public ResponseEntity<CategoryDTO> deleteCategory(@PathVariable Long category_id) {
        return new ResponseEntity<>(categoryService.deleteCategory(category_id), HttpStatus.OK);

    }


    @RequestMapping(value = "/public/categories/{category_id}",method = RequestMethod.GET)
    public ResponseEntity<String> getCategoryById(@PathVariable Long category_id) {
        return new ResponseEntity<>(categoryService.getCategory(category_id),HttpStatus.OK);
    }


    @RequestMapping(value = "/admin/public/categories/{category_id}",method = RequestMethod.PUT)
    public ResponseEntity<CategoryDTO> updateCategory(@Valid @RequestBody CategoryDTO category,@PathVariable Long category_id) {
          CategoryDTO categoryDTO=categoryService.updateCategory(category,category_id);
            return new  ResponseEntity<>(categoryDTO,HttpStatus.OK);

    }

    //using of @RequestParam Not included in project

    @RequestMapping(value = "public/echo",method = RequestMethod.GET)
    public ResponseEntity<String> getEcho(@RequestParam(name ="message",required = false) String message) {
        return new ResponseEntity<>(message,HttpStatus.OK);
    }



}
