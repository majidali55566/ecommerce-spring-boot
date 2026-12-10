package com.majid.ecommerce.identity.controller;

import com.majid.ecommerce.common.config.JwtConfig;
import com.majid.ecommerce.common.entity.CustomUserPrincipal;
import com.majid.ecommerce.common.services.JwtService;
import com.majid.ecommerce.identity.dto.*;
import com.majid.ecommerce.identity.repository.UserRepository;
import com.majid.ecommerce.identity.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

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
        cookie.setPath("/");
        cookie.setSecure(true);
        cookie.setMaxAge((int)jwtConfig.refreshTokenExpiration());
        response.addCookie(cookie);
        return ResponseEntity.ok().body(accessToken);
    }


}
