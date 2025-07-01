package com.ecommerce.project.controller;

import com.ecommerce.project.model.Cart;
import com.ecommerce.project.payload.CartDTO;
import com.ecommerce.project.repositories.CartRepo;
import com.ecommerce.project.service.CartService;
import com.ecommerce.project.utils.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CartController {

    @Autowired
    private CartService cartService;
    @Autowired
    private AuthUtil authUtil;
    @Autowired
    private CartRepo cartRepo;
//adding products into cart
    @PostMapping("carts/products/{productId}/quantity/{quantity}")
    public ResponseEntity<?> addProductToCart(@PathVariable Long productId, @PathVariable Integer quantity) {
        CartDTO cart =cartService.addProductToCart(productId,quantity);
        return new ResponseEntity<>(cart, HttpStatus.CREATED);
    }

    //get All Carts
    @GetMapping("/carts")
    public ResponseEntity<List<CartDTO>> getAllCarts() {
        List<CartDTO> carts=cartService.getAllCarts();
        return new ResponseEntity<>(carts, HttpStatus.OK);
    }

    //getting specific user cart
    @GetMapping("/cart")
    public ResponseEntity<CartDTO> getCart() {
        //email
        String email= authUtil.loggedInEmail();
        //cartId
        Cart cart=cartRepo.findCartByEmail(email);
        Long cartId=cart.getCartId();
        CartDTO cartDTO=cartService.getCart(email,cartId);
        return new ResponseEntity<>(cartDTO, HttpStatus.OK);
    }

    @PutMapping("/cart/products/{productId}/quantity/{operation}")
    public ResponseEntity<?> updateCartProduct(@PathVariable Long productId, @PathVariable String operation) {
        CartDTO cartDTO=cartService.updateProductQuantityInCart(productId,
                operation.equalsIgnoreCase("delete")?-1:1);
        return new ResponseEntity<>(cartDTO, HttpStatus.OK);
    }

    @DeleteMapping("/carts/{cartId}/product/{productId}")
    public ResponseEntity<?> deleteProductFromCart(@PathVariable Long cartId, @PathVariable Long productId) {
        String status=cartService.deleteProductfromCart(cartId,productId);
        return new ResponseEntity<>(status, HttpStatus.OK);
    }


}
