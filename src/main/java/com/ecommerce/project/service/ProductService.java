package com.ecommerce.project.service;

import com.ecommerce.project.payload.ProductDTO;
import com.ecommerce.project.payload.ProductResponce;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface ProductService {
    ProductDTO addProduct(Long categoryId, ProductDTO productDTO);

    ProductResponce getAllCategory(Integer pageNo, Integer pageSize, String sortOrder, String sortBy);

    ProductResponce getProductsByCategoryId(Long categoryId, Integer pageNo, Integer pageSize, String orderBy, String sortBy);

    ProductResponce getProductsByKeyword(String sortBy, Integer pageNo, Integer pageSize, String orderBy, String keyword);

    ProductDTO updateProduct(Long productId, ProductDTO productDTO);

    ProductDTO deleteProduct(Long productId);

    ProductDTO updateImage(MultipartFile image, Long productId) throws IOException;
}
