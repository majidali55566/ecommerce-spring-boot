package com.majid.ecommerce.cart.controller;

import com.majid.ecommerce.cart.dto.CartItemResponse;
import com.majid.ecommerce.cart.dto.CartResponse;
import com.majid.ecommerce.cart.dto.CreateCartItemRequest;
import com.majid.ecommerce.cart.entity.Cart;
import com.majid.ecommerce.cart.service.CartService;
import com.majid.ecommerce.identity.api.CustomUserPrincipal;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Objects;

@RestController
@RequestMapping("/carts")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;
    private static final String GUEST_TOKEN_COOKIE = "guest-token";


    @PostMapping("/items")
    public ResponseEntity<CartResponse> addToCart(
            @Valid @RequestBody CreateCartItemRequest request,

            @CookieValue(name = GUEST_TOKEN_COOKIE, required = false)
            String guestToken,

            @AuthenticationPrincipal
            CustomUserPrincipal principal,

            HttpServletResponse response
    ) {

        if (principal != null) {
          CartResponse customerCartResponse=  cartService.addToCustomerCart(
                    principal.getUserId(),
                    request.variantId(),
                    request.quantity()
            );

            return ResponseEntity.ok(customerCartResponse);
        }
        Cart updatedGuestCart=cartService.addToGuestCart( guestToken,
                request.variantId(),
                request.quantity());

        String updatedGuestToken = updatedGuestCart.getGuestToken();

        if (!Objects.equals(updatedGuestToken,guestToken)) {
            ResponseCookie cookie = ResponseCookie
                    .from(GUEST_TOKEN_COOKIE, updatedGuestToken)
                    .httpOnly(true)
                    .secure(true)
                    .path("/")
                    .sameSite("Lax")
                    .maxAge(Duration.ofDays(30))
                    .build();

            response.addHeader("Set-Cookie", cookie.toString()
            );
        }

        return ResponseEntity.ok(CartResponse.from(updatedGuestCart));
    }
}
