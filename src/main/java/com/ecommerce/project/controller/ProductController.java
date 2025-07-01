package com.ecommerce.project.controller;

import com.ecommerce.project.configuration.AppConst;
import com.ecommerce.project.payload.ProductDTO;
import com.ecommerce.project.payload.ProductResponce;
import com.ecommerce.project.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api")
public class ProductController {

    @Autowired
    private ProductService productService;


    //add productDTO into db
    @PostMapping("admin/categories/{categoryId}/product")
    public ResponseEntity<ProductDTO> addProduct(
           @Valid @RequestBody ProductDTO productDTO
            ,@PathVariable(name="categoryId") Long categoryId
    )
    {
       ProductDTO addedProduct=productService.addProduct(categoryId,productDTO);
        return new ResponseEntity<>(addedProduct, HttpStatus.CREATED);
    }


    //getting all the products
    @GetMapping("public/products")
    public ResponseEntity<ProductResponce>
    getAllProducts(@RequestParam(name = "pageNo",defaultValue = AppConst.Page_Number,required = false) Integer pageNo,
                   @RequestParam(name = "pageSize",defaultValue = AppConst.Page_Size,required = false) Integer pageSize,
                   @RequestParam(name = "orderBy",defaultValue = AppConst.SORT_ORDER) String sortOrder,
                   @RequestParam(name = "sortBy",defaultValue = AppConst.SORT_PRODUCT_BY) String sortBy)
    {
                ProductResponce productResponce=productService.getAllCategory(pageNo,pageSize,sortOrder,sortBy);
                return new ResponseEntity<>(productResponce, HttpStatus.OK);
    }


    //getting product by categoryId
    @GetMapping("public/categories/{categoryId}/products")
    public ResponseEntity<ProductResponce> getProductById
    (
    @PathVariable(name="categoryId") Long categoryId,
    @RequestParam(name = "pageNo",defaultValue = AppConst.Page_Number,required = false) Integer pageNo,
    @RequestParam(name = "pageSize",defaultValue = AppConst.Page_Size,required = false) Integer pageSize,
    @RequestParam(name = "orderBy",defaultValue = AppConst.SORT_ORDER) String orderBy,
    @RequestParam(name = "sortBy",defaultValue = AppConst.SORT_PRODUCT_BY) String sortBy
    )
    {
        ProductResponce productResponce=productService.getProductsByCategoryId(categoryId,pageNo,pageSize,orderBy,sortBy);
        return new ResponseEntity<>(productResponce, HttpStatus.OK);
    }

    //getting product by keyword
    @GetMapping("/public/products/keyword/{keyword}")
    public ResponseEntity<ProductResponce> getProductByKey
    (
    @PathVariable(name="keyword") String keyword,
    @RequestParam(name = "pageNo",defaultValue = AppConst.Page_Number,required = false) Integer pageNo,
    @RequestParam(name = "pageSize",defaultValue = AppConst.Page_Size,required = false) Integer pageSize,
    @RequestParam(name = "orderBy",defaultValue = AppConst.SORT_ORDER) String sortOrder,
    @RequestParam(name = "sortBy",defaultValue = AppConst.SORT_PRODUCT_BY) String sortBy
    )
    {
        ProductResponce productResponce=productService.getProductsByKeyword(sortBy,pageNo,pageSize,sortOrder,keyword);
        return new ResponseEntity<>(productResponce, HttpStatus.OK);
    }

    //updating the product using product id

    @PutMapping("admin/product/{productId}")
    public ResponseEntity<ProductDTO> updateProduct
            ( @PathVariable(name = "productId") Long productId,
              @Valid @RequestBody ProductDTO productDTO
            )
    {
        ProductDTO updatedProduct =productService.updateProduct(productId, productDTO);
        return new ResponseEntity<>(updatedProduct, HttpStatus.OK);
    }


    //delete product from db
    @DeleteMapping("admin/product/{productId}")
    public ResponseEntity<ProductDTO> deleteProduct
    (@PathVariable(name="productId")
     Long productId
    )
    {
        ProductDTO deletedProductDTO =productService.deleteProduct(productId);
       return new ResponseEntity<>(deletedProductDTO, HttpStatus.OK);
    }


    //updating product image

    @PutMapping("products/{productId}/image")
    public ResponseEntity<ProductDTO> updateProductImage
            (@PathVariable(name="productId") Long productId,
             @RequestParam("image")MultipartFile image
            ) throws IOException
    {
        ProductDTO productDTO=productService.updateImage(image,productId);
        return new ResponseEntity<>(productDTO, HttpStatus.OK);
    }



}
