package com.majid.ecommerce.cart.repository;

import com.majid.ecommerce.cart.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;



public interface CartItemRepository extends JpaRepository<CartItem,Long> {

}
