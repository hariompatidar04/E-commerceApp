package com.ecommerce.project.service;

import com.ecommerce.project.exception.ApiException;
import com.ecommerce.project.exception.ResourceNotFoundException;
import com.ecommerce.project.model.Cart;
import com.ecommerce.project.model.CartItem;
import com.ecommerce.project.model.Category;
import com.ecommerce.project.model.Product;
import com.ecommerce.project.payload.CartDTO;
import com.ecommerce.project.payload.ProductDTO;
import com.ecommerce.project.payload.ProductResponce;
import com.ecommerce.project.repositories.CartItemRepo;
import com.ecommerce.project.repositories.CartRepo;
import com.ecommerce.project.repositories.CategoryRepo;
import com.ecommerce.project.repositories.ProductRepo;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private CartRepo cartRepo;
    private final CategoryRepo categoryRepo;
    private final ProductRepo productRepo;
    private final ModelMapper modelMapper;
    private final FileService fileService;

    @Value("${project.image}")
    private String path;
    @Autowired
    private CartService cartService;
    @Autowired
    private CartItemRepo cartItemRepo;

    public ProductServiceImpl(CategoryRepo categoryRepo, ProductRepo productRepo, ModelMapper modelMapper, FileService fileService) {
        this.categoryRepo = categoryRepo;
        this.productRepo = productRepo;
        this.modelMapper = modelMapper;
        this.fileService = fileService;
    }



    //add product into db
    @Override
    public ProductDTO addProduct(Long categoryId, ProductDTO productDTO) {
        Category category =categoryRepo.findById(categoryId).orElseThrow(
                () -> new ResourceNotFoundException("Category", "id", categoryId)
        );

        //check the product is  already exist or not
        List<Product> products=category.getProducts();
        boolean isProductNotExist=true;
        for (Product value : products) {
            if (value.getProductName().equals(productDTO.getProductName())) {
                isProductNotExist = false;
                break;
            }
        }

        //if exist then throw exception
        if(!isProductNotExist)
        {
            throw new ApiException("Product already exists");
        }
        //else save the product into db
        else
        {
            Product product=modelMapper.map(productDTO,Product.class);
            product.setCategory(category);
            product.setImage("default.png");
            double spacialPrice= productDTO.getPrice()-(productDTO.getDiscount()*0.01)* productDTO.getPrice();
            product.setSpecialPrice(spacialPrice);
            productRepo.save(product);
            return modelMapper.map(product,ProductDTO.class);
        }
    }




  //getting all products
    @Override
    public ProductResponce getAllCategory(Integer pageNo, Integer pageSize, String sortOrder, String sortBy) {
        Sort sortProducts=sortOrder.equalsIgnoreCase("asc")?
                Sort.by(sortBy).ascending():Sort.by(sortBy).descending();
        Pageable pageDetail= PageRequest.of(pageNo,pageSize,sortProducts);
        Page<Product> products=productRepo.findAll(pageDetail);
        List<Product> productList=products.getContent();
        return getProductResponceForGetByKeyword(pageDetail, products);
    }


    //get All Product using CategoryId
    @Override
    public ProductResponce getProductsByCategoryId(Long categoryId, Integer pageNo, Integer pageSize, String sortOrder, String sortBy) {
        Category category=categoryRepo.findById(categoryId).orElseThrow(
                () -> new ResourceNotFoundException("Category", "id", categoryId)
        );
        Sort sortProducts=sortOrder.equalsIgnoreCase("asc")? Sort.by(sortBy).ascending():Sort.by(sortBy).descending();
        Pageable pageDetail= PageRequest.of(pageNo,pageSize,sortProducts);
        Page<Product> products=productRepo.findByCategoryOrderByPriceAsc(category,pageDetail);
        List<Product> productList=products.getContent();
        return getProductResponceForGetByKeyword(pageDetail, products);

    }



    //get product by keyword
    @Override
    public ProductResponce getProductsByKeyword(String sortBy, Integer pageNo, Integer pageSize, String sortOrder, String keyword) {
        Sort sortProducts=sortOrder.equalsIgnoreCase("asc")?
                Sort.by(sortBy).ascending():Sort.by(sortBy).descending();
        Pageable pageDetail= PageRequest.of(pageNo,pageSize,sortProducts);
        Page<Product>products=productRepo.findByProductNameContainingIgnoreCase(keyword,pageDetail);
        List<Product> productList=products.getContent();
        return getProductResponceForGetByKeyword(pageDetail, products);
    }

    private ProductResponce getProductResponceForGetByKeyword(Pageable pageDetail, Page<Product> products) {
        List<Product> productList=products.getContent();
        if(productList.isEmpty()) {
            throw new ApiException("No products found");
        }
        List<ProductDTO> productDTOList=productList.stream().map(product ->modelMapper.map(product,ProductDTO.class)).toList();
        ProductResponce productResponce=new ProductResponce();
        productResponce.setContent(productDTOList);
        productResponce.setPageNumber(pageDetail.getPageNumber());
        productResponce.setPageSize(pageDetail.getPageSize());
        productResponce.setTotalElements(products.getTotalElements());
        productResponce.setTotalPages(products.getTotalPages());
        productResponce.setLastPage(products.isLast());
        return productResponce;
    }


    //updating product by product id
    @Override
    public ProductDTO updateProduct(Long productId, ProductDTO productDTO) {
        Product savedProduct=productRepo.findById(productId).orElseThrow(
                () -> new ResourceNotFoundException("Product", "id", productId)
        );

        //if product already exist then throw exception
        if(productRepo.findByProductName(productDTO.getProductName())!=null){
            throw new ApiException("Product already exists");
        }
        savedProduct.setProductName(productDTO.getProductName());
        savedProduct.setDiscount(productDTO.getDiscount());
        double spacialPrice= productDTO.getPrice()-(productDTO.getDiscount()*0.01)* productDTO.getPrice();
        savedProduct.setSpecialPrice(spacialPrice);
        savedProduct.setPrice(productDTO.getPrice());
        savedProduct.setQuantity(productDTO.getQuantity());
        savedProduct.setDescription(productDTO.getDescription());
        Product updatedProduct =productRepo.save(savedProduct);


        /// cart repo logic

        //getting all the carts where the particular product are exist
        List<Cart> carts = cartRepo.findCartsByProductId(productId);

        //map all the cart int cartDTOs and its item which is products into Product DTOs and return as list
        List<CartDTO> cartDTOs = carts.stream().map(cart -> {
            CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);

            List<ProductDTO> products = cart.getCartItems().stream()
                    .map(p -> modelMapper.map(p.getProduct(), ProductDTO.class)).collect(Collectors.toList());

            cartDTO.setProducts(products);

            return cartDTO;

        }).collect(Collectors.toList());


        //update every cart
        cartDTOs.forEach(cart -> cartService.updateProductInCart(cart.getCartId(), productId));


        return modelMapper.map(updatedProduct,ProductDTO.class);
    }




    @Transactional
    @Override
    public ProductDTO deleteProduct(Long productId) {
        System.out.println("Looking for product with ID: " + productId);

        Product product = productRepo.findProductByProductId(productId).orElseThrow(
                () -> new ResourceNotFoundException("Product", "id", productId)
        );
        productRepo.delete(product);
        cartService.refreshCart();
        return modelMapper.map(product, ProductDTO.class);
    }


    //updating product image
    @Override
    public ProductDTO updateImage(MultipartFile image, Long productId) throws IOException {
        //getting product from db
        Product dbProduct=productRepo.findById(productId).orElseThrow(
                () -> new ResourceNotFoundException("Product", "id", productId)
        );
        //setting the path of the file
         //uplode image on the server
        //get the file name of uploded image
        String fileName=fileService.uplodeImage(path,image);
        dbProduct.setImage(fileName);
        //save the product int productRepo
        Product updatedProduct=productRepo.save(dbProduct);
        //mapped into ProductDTO
        return modelMapper.map(updatedProduct,ProductDTO.class);
    }



}
