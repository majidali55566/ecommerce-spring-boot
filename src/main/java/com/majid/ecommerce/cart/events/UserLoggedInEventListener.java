package com.majid.ecommerce.cart.events;

import com.majid.ecommerce.cart.service.CartService;
import com.majid.ecommerce.identity.api.UserLoggedInEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserLoggedInEventListener {
    private final CartService cartService;

    @EventListener
    public void handle(UserLoggedInEvent userLoggedInEvent){
        if(userLoggedInEvent.guestToken() == null || userLoggedInEvent.guestToken().isBlank()){
            return;
        }
        cartService.mergeGuestCartIntoCustomerCart(userLoggedInEvent.guestToken(), userLoggedInEvent.userId());
    }
}
