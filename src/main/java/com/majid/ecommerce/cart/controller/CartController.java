package com.majid.ecommerce.cart.controller;

import com.majid.ecommerce.cart.dto.CreateCartItemRequest;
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

@RestController
@RequestMapping("/carts")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;
    private static final String GUEST_TOKEN_COOKIE = "guest-token";


    @PostMapping("/items")
    public ResponseEntity<Void> addToCart(
            @Valid @RequestBody CreateCartItemRequest request,

            @CookieValue(
                    name = GUEST_TOKEN_COOKIE,
                    required = false
            )
            String guestToken,

            @AuthenticationPrincipal
            CustomUserPrincipal principal,

            HttpServletResponse response
    ) {

        if (principal != null) {

            cartService.addToCustomerCart(
                    principal.getUserId(),
                    request.variantId(),
                    request.quantity()
            );

            return ResponseEntity.noContent().build();
        }

        String updatedGuestToken = cartService.addToGuestCart(
                guestToken,
                request.variantId(),
                request.quantity()
        );

        if (!updatedGuestToken.equals(guestToken)) {
            ResponseCookie cookie = ResponseCookie
                    .from(GUEST_TOKEN_COOKIE, updatedGuestToken)
                    .httpOnly(true)
                    .secure(true)
                    .path("/api/v1/carts")
                    .sameSite("Lax")
                    .maxAge(Duration.ofDays(30))
                    .build();

            response.addHeader(
                    "Set-Cookie",
                    cookie.toString()
            );
        }

        return ResponseEntity.noContent().build();
    }

}
