package com.majid.ecommerce.identity.controller;

import com.majid.ecommerce.identity.config.JwtConfig;
import com.majid.ecommerce.identity.api.CustomUserPrincipal;
import com.majid.ecommerce.identity.service.JwtService;
import com.majid.ecommerce.identity.dto.*;
import com.majid.ecommerce.identity.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final JwtConfig jwtConfig;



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
    public void resendVerficationOtp(@Valid @RequestBody ResendTokenRequest request) {
        userService.resendOtp(request);
    }

    @PostMapping("/login")
    public ResponseEntity<String> loginUser(@RequestBody LoginUserRequest request, HttpServletResponse response) {
      Authentication auth= authManager.authenticate(new UsernamePasswordAuthenticationToken(
                request.email(), request.password()
        ));
        CustomUserPrincipal user=(CustomUserPrincipal) auth.getPrincipal();

        String accessToken=jwtService.generateAccessToken(user);
        String refreshToken=jwtService.generateRefreshToken(user);

        var cookie=new Cookie("refreshToken",refreshToken);
        cookie.setHttpOnly(true);
        cookie.setPath("/auth/refresh-token");
        cookie.setSecure(true);
        cookie.setMaxAge((int)jwtConfig.refreshTokenExpiration());
        response.addCookie(cookie);

        return ResponseEntity.ok().body(accessToken);
    }


    @PostMapping("/refresh-token")
    public ResponseEntity<String> refreshToken(
            @CookieValue(value = "refreshToken",required = false) String refreshToken
    ) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Refresh token is missing");
        }
        String newAccessToken = userService.refreshAccessToken(refreshToken);
        return ResponseEntity.ok(newAccessToken);
    }
}
