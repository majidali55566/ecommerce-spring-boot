package com.majid.ecommerce.vendor.controller;

import com.majid.ecommerce.common.entity.CustomUserPrincipal;
import com.majid.ecommerce.common.exceptions.ResourceNotFoundException;
import com.majid.ecommerce.identity.dto.RoleType;
import com.majid.ecommerce.identity.entity.User;
import com.majid.ecommerce.identity.repository.UserRepository;
import com.majid.ecommerce.vendor.dto.ApplyVendorRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/vendors")
@RequiredArgsConstructor
public class VendorController {


    private final UserRepository userRepository;

    @PostMapping("/apply")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<String> apply(@Valid @RequestBody ApplyVendorRequest request
    , @AuthenticationPrincipal CustomUserPrincipal  principal){

        User user =userRepository.findById(principal.getUserId()).orElseThrow(()->new ResourceNotFoundException("User not found"));
        boolean hasCorrectRole=user.getRoles()!=null && user.getRoles().stream().anyMatch(r->r.getRoleName()==RoleType.ROLE_CUSTOMER.name());
        if(!user.getIsVarified() && !hasCorrectRole) throw new BadCredentialsException("Invalid credentials");




        return ResponseEntity.ok("testing with verified user");
    }
}
