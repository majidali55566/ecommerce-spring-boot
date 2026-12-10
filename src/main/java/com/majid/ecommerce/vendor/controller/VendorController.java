package com.majid.ecommerce.vendor.controller;

import com.majid.ecommerce.common.config.JwtConfig;
import com.majid.ecommerce.common.entity.CustomUserPrincipal;
import com.majid.ecommerce.common.services.JwtService;
import com.majid.ecommerce.vendor.dto.ApplyStoreRequest;
import com.majid.ecommerce.vendor.dto.UpdateStoreRequest;
import com.majid.ecommerce.vendor.dto.VendorResponse;
import com.majid.ecommerce.vendor.entity.Store;
import com.majid.ecommerce.vendor.mapper.StoreMapper;
import com.majid.ecommerce.vendor.service.StoreService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/vendors")
@RequiredArgsConstructor
public class VendorController {

    private final StoreService storeService;
    private final JwtService jwtService;
    private final JwtConfig jwtConfig;
    private final StoreMapper storeMapper;

    @PostMapping("/store")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<VendorResponse> apply(@Valid @RequestBody ApplyStoreRequest request
            , @AuthenticationPrincipal CustomUserPrincipal principal, HttpServletResponse response) {
        Store vendorApplication = storeService.applyForStore(request, principal.getUserId());
        var customPrinciple = CustomUserPrincipal.from(vendorApplication.getUser());
        var accessToken = jwtService.generateAccessToken(customPrinciple);
        var refreshToken = jwtService.generateRefreshToken(customPrinciple);
        var cookie = new Cookie("refreshToken", refreshToken);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setSecure(true);
        cookie.setMaxAge((int) jwtConfig.refreshTokenExpiration());
        response.addCookie(cookie);
        VendorResponse vendorResponse = storeMapper.toApplyVendorResponseDto(vendorApplication, accessToken);
        return ResponseEntity.status(HttpStatus.CREATED).body(vendorResponse);
    }

    @GetMapping("/store")
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<VendorResponse> me(@AuthenticationPrincipal CustomUserPrincipal principal) {
        VendorResponse response = storeService.me(principal.getUserId());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/store")
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<VendorResponse> updateStore(
            @Valid @RequestBody UpdateStoreRequest request
            , @AuthenticationPrincipal CustomUserPrincipal principal

    ) {
        VendorResponse vendorResponse = storeService.updateStoreByUserId(request, principal.getUserId());
        return ResponseEntity.ok(vendorResponse);
    }

}
