package com.ecommerce.project.service;

import com.ecommerce.project.exception.ApiException;
import com.ecommerce.project.exception.ResourceNotFoundException;
import com.ecommerce.project.model.Cart;
import com.ecommerce.project.model.CartItem;
import com.ecommerce.project.model.Product;
import com.ecommerce.project.payload.CartDTO;
import com.ecommerce.project.payload.ProductDTO;
import com.ecommerce.project.repositories.CartItemRepo;
import com.ecommerce.project.repositories.CartRepo;
import com.ecommerce.project.repositories.ProductRepo;
import com.ecommerce.project.utils.AuthUtil;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private  CartRepo cartRepo;
    @Autowired
    private ProductRepo productRepo;
    @Autowired
    private AuthUtil authUtil;
    @Autowired
    private CartItemRepo cartIteamRepo;
    @Autowired
    private ModelMapper modelMapper ;
    @Autowired
    private CartItemRepo cartItemRepo;

    Logger log = LoggerFactory.getLogger(CartServiceImpl.class);
    @Override
    public CartDTO addProductToCart(Long productId, Integer quantity) {
       //cart is existing or create one
        //at that point cart item is null
        Cart cart=createCart();
        //fatching  product details
        Product product=productRepo.findById(productId).orElseThrow(ResourceNotFoundException::new);
        //fatching product from cartItemrepo is exist or not
        CartItem cartItem =cartIteamRepo.findCartItemByProductIdAndCartId(productId,cart.getCartId());
        //perform validation
        if(cartItem!=null){
            throw new ApiException("Product already exists In the Cart");
        }
        else if(product.getQuantity()==0){
            throw new ApiException("Product is Not Available");
        }
       else if(quantity>product.getQuantity()){
            throw new ApiException("Please Add quantity below "+product.getQuantity()+" to the cart");
        }

        //create cartIteam
        CartItem newCartItem=new CartItem();
        newCartItem.setProduct(product);
        newCartItem.setQuantity(quantity);
        newCartItem.setCart(cart);
        newCartItem.setDiscount(product.getDiscount());
        newCartItem.setProductPrice(product.getPrice());
        cartIteamRepo.save(newCartItem);
        cart.setTotalPrice(cart.getTotalPrice()+(product.getSpecialPrice()*quantity));
        cartRepo.save(cart);
        //update product quantity

        //this is only for frontend purpose there is not part of db operation
        CartDTO cartDTO=modelMapper.map(cart,CartDTO.class);
        List<CartItem> cartItems=cart.getCartItems();
        Stream<ProductDTO> productStream=cartItems.stream().map(item->
                {
                    ProductDTO map =modelMapper.map(item.getProduct(), ProductDTO.class);
                    map.setQuantity(item.getQuantity());
                    return map;
                }
        );

        cartDTO.setProducts(productStream.toList());
        //if they can create problem so it can be removed
        cartDTO.setTotalPrice(cart.getTotalPrice());
        return cartDTO;
    }

    private Cart createCart(){
        Cart userCart=cartRepo.findCartByEmail((authUtil.loggedInEmail()));
        if(userCart!=null){
            return userCart;
        }
        Cart cart=new Cart();
        cart.setTotalPrice(0.0);
        cart.setUser(authUtil.loggedInUser());
        Cart newCart=cartRepo.save(cart);
        return newCart;
    }


    @Override
    public List<CartDTO> getAllCarts() {

        //List of cart get
        List<Cart> carts=cartRepo.findAll();

        if (carts.isEmpty()) {
            throw new ApiException("No cart exists");
        }

        List<CartDTO> cartDTOs=carts.stream()
                .map(cart->{
            CartDTO cartDTO=modelMapper.map(cart,CartDTO.class);

            Stream<ProductDTO> product=cart.getCartItems().stream().map(map->{
                ProductDTO productDTO=modelMapper.map(map.getProduct(), ProductDTO.class);
                productDTO.setQuantity(map.getQuantity());
                return productDTO;
            });
            cartDTO.setTotalPrice(cart.getTotalPrice());
            cartDTO.setProducts(product.collect(Collectors.toList()));
                  return cartDTO;
                }
        ).collect(Collectors.toList());


        return cartDTOs;
    }


    @Override
    public CartDTO getCart(String email, Long cartId) {
        //find cart of user which is currently logged in
        Cart cart=cartRepo.getCartByEmailAndCartId(email,cartId);
        //validate if the cart is null
        if(cart==null){
            throw new ResourceNotFoundException("cart","cartId",cartId);
        }
        if(cart.getCartItems().isEmpty()){
            CartDTO cartDTO=modelMapper.map(cart,CartDTO.class);
            cartDTO.setTotalPrice(0.0);
            return cartDTO;
        }
        //return Stream of ProductDTO map cart.item.product->ProductDTO

        Stream<ProductDTO> products=cart.getCartItems().stream().map(
                map->{
                    ProductDTO productDTO=modelMapper.map(map.getProduct(), ProductDTO.class);
                    productDTO.setProductName(map.getProduct().getProductName());
                    productDTO.setImage(map.getProduct().getImage());
                    productDTO.setDescription(map.getProduct().getDescription());
                    productDTO.setQuantity(map.getProduct().getQuantity());
                    productDTO.setDiscount(map.getDiscount());
                    productDTO.setPrice(map.getProduct().getPrice());
                    productDTO.setSpecialPrice(map.getProduct().getSpecialPrice());
                    return productDTO;
                }
        );
        CartDTO cartDTO=modelMapper.map(cart,CartDTO.class);
        cartDTO.setProducts(products.toList());
        cartDTO.setTotalPrice(cart.getTotalPrice());
        return cartDTO;

    }


    //the anotation help use if any part of the method will be failed the method is roll back it ensure data integrity
    @Transactional
    @Override
    public CartDTO updateProductQuantityInCart(Long productId, Integer quantity) {
        //fatching current user email
        String email=authUtil.loggedInEmail();
        //fatching cart for specfic user
        Cart userCart=cartRepo.findCartByEmail(email);

        Long cartId=userCart.getCartId();

        Cart cart=cartRepo.findById(cartId)
                .orElseThrow(()->new ResourceNotFoundException("cart","cartId",cartId));

        Product product=productRepo.findById(productId)
                .orElseThrow(()->new ResourceNotFoundException("product","productId",productId));

        if(product.getQuantity()==0){
            throw new ApiException(product.getProductName()+" is Not Available");
        }

        CartItem cartIteam=cartItemRepo.findCartItemByProductIdAndCartId(productId,cartId);
        if(cartIteam==null){
            throw new ApiException("product "+product.getProductName()+" does not exist");
        }

       else if(product.getQuantity()<(cartIteam.getQuantity()+quantity)){
            throw new ApiException("Please ,make an order of the "+product.getProductName()+" less the or equal to the quantity"+product.getQuantity());
        }

        //get new quantity
        int newQuantity=cartIteam.getQuantity()+quantity;
        //validation for negative quantity
        if(newQuantity<0){
            throw new ApiException("The resulting quantity cannot be negative");
        }

        //if we delete product from cart and its quantity is 0 then romove it from cart
        if(newQuantity==0){
            deleteProductfromCart(productId,cartId);
        }

        else{
            cartIteam.setProductPrice(product.getSpecialPrice());
            cartIteam.setQuantity(cartIteam.getQuantity()+(quantity));
            cartIteam.setDiscount(product.getDiscount());
            //after the update cart price will be
            cart.setTotalPrice(cart.getTotalPrice()+(cartIteam.getProductPrice()*quantity));
            cartRepo.save(cart);
        }

        CartItem updatedItem=cartIteamRepo.save(cartIteam);

        if(updatedItem.getQuantity()==0){
            cartIteamRepo.deleteById(updatedItem.getCartItemId());
        }
        CartDTO cartDTO=modelMapper.map(cart,CartDTO.class);

        List<CartItem> cartItems=cart.getCartItems();
        Stream<ProductDTO> products=cartItems.stream().map(
                map->{
                    ProductDTO productDTO=modelMapper.map(map.getProduct(), ProductDTO.class);
                    productDTO.setQuantity(map.getQuantity());
                    return productDTO;
                }
        );
        cartDTO.setProducts(products.toList());
        cartDTO.setTotalPrice(cart.getTotalPrice());
        return cartDTO;
    }



    @Transactional
    @Override
    public String deleteProductfromCart(Long cartId, Long productId) {

        //getting cart using cartId
        Cart cart = cartRepo.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId", cartId));

        //fetching cartItem by productId and cartId
        CartItem cartItem = cartItemRepo.findCartItemByProductIdAndCartId(productId,cartId);

        if (cartItem == null) {
            throw new ResourceNotFoundException("Product", "productId", productId);
        }
        cartItemRepo.deleteCartItemByProductIdAndCartId(productId,cartId);
        return "Product " + cartItem.getProduct().getProductName() + " removed from the cart !!!";
    }

    @Override
    public void updateProductInCart(Long cartId, Long productId){
        //find cart from cartRepo
        Cart cart = cartRepo.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId", cartId));

//        find product from product repo
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

        //find product into cartItem
        CartItem cartItem = cartItemRepo.findCartItemByProductIdAndCartId(cartId, productId);

        //validating them
        if (cartItem == null) {
            throw new ApiException("Product " + product.getProductName() + " not available in the cart!!!");
        }

//        update cartPrice
        double cartPrice = cart.getTotalPrice()
                - (cartItem.getProductPrice() * cartItem.getQuantity());

        cartItem.setProductPrice(product.getSpecialPrice());

        cart.setTotalPrice(cartPrice
                + (cartItem.getProductPrice() * cartItem.getQuantity()));

        cartItem = cartItemRepo.save(cartItem);

    }


    @Override
    public void refreshCart() {
//        cart find with login user
        double totalPrice=0.0;
        Cart cart=authUtil.loggedInUser().getCart();
        List<CartItem> carts=cartItemRepo.findCartItemsByCartId(cart.getCartId());
        for(CartItem cartItem:carts){
            totalPrice=totalPrice+(cartItem.getProduct().getSpecialPrice()*cartItem.getQuantity());
        }
        cart.setTotalPrice(totalPrice);
        cart.setCartItems(carts);
        cartRepo.save(cart);
    }

}
