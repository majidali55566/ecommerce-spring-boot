package com.majid.ecommerce.cart.service;

import com.majid.ecommerce.cart.config.GuestTokenGenerator;
import com.majid.ecommerce.cart.dto.CartResponse;
import com.majid.ecommerce.cart.dto.CartStatus;
import com.majid.ecommerce.cart.entity.Cart;
import com.majid.ecommerce.cart.repository.CartRepository;
import com.majid.ecommerce.catalog.api.CatalogQuery;
import com.majid.ecommerce.catalog.api.PurchasableVariant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartService {
    private static final long GUEST_CART_EXPIRATION_DAYS=30;
    private static final int MAX_QUANTITY=98;


    private final CatalogQuery catalogQuery;
    private final CartRepository cartRepository;
    private final GuestTokenGenerator guestTokenGenerator;

    @Transactional
    public Cart addToGuestCart(String guestToken,Long variantId,Integer quantity){
        validateQuantity(quantity);
        PurchasableVariant variant=catalogQuery.getPurchasableVariant(variantId);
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
        cart.addOrIncrementItem(variant.variantId(), variant.storeId(), quantity);
        return cartRepository.save(cart);
    }

    @Transactional
    public CartResponse addToCustomerCart(Long userId, Long variantId, Integer quantity){
        validateQuantity(quantity);
        PurchasableVariant variant=catalogQuery.getPurchasableVariantForUser(variantId,userId);

        Cart cart=cartRepository.findActiveByUserId(userId).filter(Cart::isActive)
                .orElseGet(()->{
                    Cart newCart=new Cart();
                    newCart.setUserId(userId);
                    return newCart;
                });
        cart.addOrIncrementItem(variant.variantId(),variant.storeId(),quantity);
        return CartResponse.from(cartRepository.save(cart));
    }

    private static void validateQuantity(Integer quantity){
        if(quantity==null || quantity <1 || quantity > MAX_QUANTITY){
            throw new IllegalArgumentException("Quantity must be between 1 and "+MAX_QUANTITY);
        }
    }

    @Transactional
    public void mergeGuestCartIntoCustomerCart(String guestToken,Long userId){
        if(guestToken==null || guestToken.isBlank()){
            return;
        }

        cartRepository.findActiveByGuestTokenForUpdate(guestToken)
                .filter(Cart::isActive)
                .filter(guestCart->!guestCart.isExpired())
                .ifPresent(guestCart->{
                    Cart customerCart=cartRepository.findActiveByUserIdForUpdate(userId)
                            .orElseGet(()->{
                                Cart newCart=new Cart();
                                newCart.setUserId(userId);
                                return newCart;
                            });
                    if(guestCart.getId().equals(customerCart.getId()))
                        return;

                    guestCart.getItems().forEach(item->customerCart.addOrIncrementItem
                            (item.getVariantId(), item.getStoreId(), item.getQuantity()));
                    cartRepository.save(customerCart);
                    guestCart.setStatus(CartStatus.MERGED);
                    cartRepository.save(guestCart);
                    log.info("merged cart into cart id {} and guest car id {}",customerCart.getId(),guestToken);
                });

    }
}
