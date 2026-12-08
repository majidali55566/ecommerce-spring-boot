package com.majid.ecommerce.vendor.controller;

import com.majid.ecommerce.common.entity.CustomUserPrincipal;
import com.majid.ecommerce.common.exceptions.DuplicateResourceException;
import com.majid.ecommerce.common.exceptions.ResourceNotFoundException;
import com.majid.ecommerce.common.exceptions.StoreApplicationConflictException;
import com.majid.ecommerce.identity.dto.RoleType;
import com.majid.ecommerce.identity.entity.User;
import com.majid.ecommerce.identity.repository.UserRepository;
import com.majid.ecommerce.vendor.dto.ApplyVendorRequest;
import com.majid.ecommerce.vendor.dto.ApplyVendorResponse;
import com.majid.ecommerce.vendor.dto.StoreStatus;
import com.majid.ecommerce.vendor.entity.Store;
import com.majid.ecommerce.vendor.mapper.StoreMapper;
import com.majid.ecommerce.vendor.repository.StoreRepository;
import com.majid.ecommerce.vendor.service.StoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("/vendors")
@RequiredArgsConstructor
public class VendorController {


    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final StoreMapper storeMapper;
    private final StoreService storeService;

    @PostMapping("/apply")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApplyVendorResponse> apply(@Valid @RequestBody ApplyVendorRequest request
            , @AuthenticationPrincipal CustomUserPrincipal principal) {
        ApplyVendorResponse response = storeService.applyForVendor(request, principal.getUserId());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<String> me() {
        return ResponseEntity.ok("hi dear vendor");
    }
}
