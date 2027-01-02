package com.majid.ecommerce.identity.controller;

import com.majid.ecommerce.identity.api.UserLoggedInEvent;
import com.majid.ecommerce.identity.config.JwtConfig;
import com.majid.ecommerce.identity.api.CustomUserPrincipal;
import com.majid.ecommerce.identity.service.JwtService;
import com.majid.ecommerce.identity.dto.*;
import com.majid.ecommerce.identity.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Arrays;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final JwtConfig jwtConfig;
    private final ApplicationEventPublisher eventPublisher;


    @PostMapping("/register")
    public ResponseEntity<UserDto> registerUser
            (@Valid @RequestBody RegisterUserRequest request,
             UriComponentsBuilder uriBuilder) {

        UserDto userDto = userService.registerUser(request);
        var uri = uriBuilder.path("/users/{id}").buildAndExpand(userDto.userId()).toUri();
        return ResponseEntity.created(uri).body(userDto);
    }

    @PostMapping("/verify-email")
    public ResponseEntity<UserDto> verifyUserEmail(@Valid @RequestBody VerifyEmailRequest request) {
        UserDto userDto = userService.verifyUserEmail(request);
        return ResponseEntity.ok(userDto);
    }

    @PostMapping("/resend-otp")
    public void resendVerificationOtp(@Valid @RequestBody ResendTokenRequest request) {
        userService.resendOtp(request);
    }

    @PostMapping("/login")
    public ResponseEntity<String> loginUser(@RequestBody LoginUserRequest loginRequest,
                                            HttpServletRequest request,
                                            HttpServletResponse response) {
        Authentication auth = authManager.authenticate(new UsernamePasswordAuthenticationToken(
                loginRequest.email(), loginRequest.password()
        ));
        CustomUserPrincipal user = (CustomUserPrincipal) auth.getPrincipal();

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        var cookie = new Cookie("refreshToken", refreshToken);
        cookie.setHttpOnly(true);
        cookie.setPath("/auth/refresh-token");
        cookie.setSecure(true);
        cookie.setMaxAge((int) jwtConfig.refreshTokenExpiration());
        response.addCookie(cookie);

        String guestToken = extractCookie(request, "guest-token");
        if (guestToken != null && !guestToken.isBlank()) {

            eventPublisher.publishEvent(new UserLoggedInEvent(user.getUserId(), guestToken));

            ResponseCookie clearGuestCookie = ResponseCookie.from("guest-token", "")
                    .httpOnly(true)
                    .secure(true)
                    .maxAge(0)
                    .path("/")
                    .sameSite("Lax")
                    .build();
            response.addHeader("Set-Cookie", clearGuestCookie.toString());
        }

        return ResponseEntity.ok().body(accessToken);
    }

    private String extractCookie(HttpServletRequest request, String name) {
        if (request.getCookies() == null) {
            return null;
        }
        return Arrays.stream(request.getCookies())
                .filter(c -> name.equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);
    }


    @PostMapping("/refresh-token")
    public ResponseEntity<String> refreshToken(
            @CookieValue(value = "refreshToken", required = false) String refreshToken
    ) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Refresh token is missing");
        }
        String newAccessToken = userService.refreshAccessToken(refreshToken);
        return ResponseEntity.ok(newAccessToken);
    }
}
