package com.majid.ecommerce.vendor.controller;

import com.majid.ecommerce.identity.api.CustomUserPrincipal;
import com.majid.ecommerce.store.api.StoreManagement;
import com.majid.ecommerce.store.api.ApplyStoreRequest;
import com.majid.ecommerce.store.api.UpdateStoreRequest;
import com.majid.ecommerce.store.api.VendorResponse;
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
@RequestMapping("/vendors/store")
@RequiredArgsConstructor
public class VendorController {
    private final StoreManagement storeManagement;

    @PostMapping()
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<VendorResponse> apply(@Valid @RequestBody ApplyStoreRequest request
            , @AuthenticationPrincipal CustomUserPrincipal principal, HttpServletResponse response) {
        VendorResponse vendorApplication = storeManagement.applyForStore(request, principal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(vendorApplication);
    }

    @GetMapping()
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<VendorResponse> me(@AuthenticationPrincipal CustomUserPrincipal principal) {
        VendorResponse response = storeManagement.me(principal.getUserId());
        return ResponseEntity.ok(response);
    }

    @PutMapping()
    @PreAuthorize("hasRole('VENDOR')")
    public ResponseEntity<VendorResponse> updateStore(
            @Valid @RequestBody UpdateStoreRequest request
            , @AuthenticationPrincipal CustomUserPrincipal principal
    ) {
        VendorResponse vendorResponse = storeManagement.updateStore(request, principal.getUserId());
        return ResponseEntity.ok(vendorResponse);
    }

}
