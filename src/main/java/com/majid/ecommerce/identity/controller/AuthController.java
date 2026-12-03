package com.majid.ecommerce.identity.controller;

import com.majid.ecommerce.common.services.EmailService;
import com.majid.ecommerce.identity.dto.RegisterUserRequest;
import com.majid.ecommerce.identity.dto.ResendTokenRequest;
import com.majid.ecommerce.identity.dto.UserDto;
import com.majid.ecommerce.identity.dto.VerifyEmailRequest;
import com.majid.ecommerce.identity.entity.User;
import com.majid.ecommerce.identity.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@Slf4j
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {
    private final EmailService emailService;
    private final UserService userService;


    @PostMapping("/register")
    public ResponseEntity<UserDto> registerUser
            (@Valid @RequestBody RegisterUserRequest request,
             UriComponentsBuilder uriBuilder) {

        UserDto userDto = userService.registerUser(request);
        var uri = uriBuilder.path("/users/{id}").buildAndExpand(userDto.userId()).toUri();
        return ResponseEntity.created(uri).body(userDto);
    }
    @PostMapping("/verify-email")
    public ResponseEntity<UserDto> verifyUserEmail(@Valid @RequestBody VerifyEmailRequest request){
       UserDto userDto= userService.verifyUserEmail(request);
        return ResponseEntity.ok(userDto);
    }

    @PostMapping("/resend-otp")
    public void resendVerficationOtp(@Valid @RequestBody ResendTokenRequest request){
        log.info("resend-otp");
        userService.ressendOtp(request);
    }


}
