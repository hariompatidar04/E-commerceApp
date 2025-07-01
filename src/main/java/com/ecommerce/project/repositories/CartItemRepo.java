package com.ecommerce.project.repositories;

import com.ecommerce.project.model.CartItem;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CartItemRepo extends CrudRepository<CartItem,Long> {

//    CartItem findCartItemByProductIdAndCartId(Long cartId,Long productId);
@Query("SELECT ci FROM CartItem ci WHERE  ci.product.productId =?1 AND ci.cart.cartId = ?2")
CartItem findCartItemByProductIdAndCartId(Long productId,Long cartId);


//
    @Modifying
    @Query("DELETE FROM CartItem ci WHERE ci.product.productId=?1 AND  ci.cart.cartId=?2")
    void deleteCartItemByProductIdAndCartId(Long productId,Long cartId);

    @Query("SELECT c FROM CartItem c WHERE c.cart.cartId = ?1")
    List<CartItem> findByCartId(Long cartId);


    @Query("SELECT ci FROM CartItem ci WHERE ci.cart.cartId = ?1")
    List<CartItem> findCartItemsByCartId(Long cartId);



}
