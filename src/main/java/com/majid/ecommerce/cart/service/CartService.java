package com.majid.ecommerce.cart.service;

import com.majid.ecommerce.cart.config.GuestTokenGenerator;
import com.majid.ecommerce.cart.entity.Cart;
import com.majid.ecommerce.cart.repository.CartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class CartService {
    private static final long GUEST_CART_EXPIRATION_DAYS=30;

    private final CartRepository cartRepository;
    private final GuestTokenGenerator guestTokenGenerator;

    @Transactional
    public String addToGuestCart(String guestToken,Long variantId,Integer quantity){
        Cart cart;
        if(guestToken==null || guestToken.isBlank()){
            cart=new Cart();
            cart.setGuestToken(guestTokenGenerator.generateToken());
            cart.setExpiresAt(OffsetDateTime.now().plusDays(GUEST_CART_EXPIRATION_DAYS));
        }else {
            cart=cartRepository.findActiveByGuestToken(guestToken).filter(Cart::isActive)
                    .filter(existing->!existing.isExpired())
                    .orElseThrow(()->new IllegalArgumentException("Guest cart not found or expired"));
        }
        cart.addOrIncrementItem(variantId,quantity);
        Cart savedCart=cartRepository.save(cart);
        return savedCart.getGuestToken();
    }

    @Transactional
    public void addToCustomerCart(Long userId,Long variantId,Integer quantity){
        Cart cart=cartRepository.findActiveByUserId(userId).filter(Cart::isActive)
                .orElseGet(()->{
                    Cart newCart=new Cart();
                    newCart.setUserId(userId);
                    return newCart;
                });
        cart.addOrIncrementItem(variantId,quantity);
        cartRepository.save(cart);
    }
}
