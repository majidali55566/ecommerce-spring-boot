package com.majid.ecommerce.identity.service;

import com.majid.ecommerce.common.exceptions.ResourceNotFoundException;
import com.majid.ecommerce.identity.api.IdentityUserApi;
import com.majid.ecommerce.identity.api.UserIdentity;
import com.majid.ecommerce.identity.api.RoleType;
import com.majid.ecommerce.identity.entity.Role;
import com.majid.ecommerce.identity.entity.User;
import com.majid.ecommerce.identity.repository.RoleRepository;
import com.majid.ecommerce.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserIdentityImp implements IdentityUserApi {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @Override
    @Transactional(readOnly = true)
    public UserIdentity getUserIdentity(Long userId) {
       User user= userRepository.findByIdWithRoles
                (userId).orElseThrow(()->new ResourceNotFoundException("User not found"));
        Set<String> roles=user.getRoles()
                .stream().map(r->r.getRoleName()).collect(Collectors.toSet());

        return new
                UserIdentity(user.getUserId(),user.getFirstName(),user.getEmail(),user.getIsVerified(),roles);
    }

    @Override
    @Transactional
    public void assignVendorRole(Long userId) {
        User user= userRepository.findByIdWithRoles
                (userId).orElseThrow(()->new ResourceNotFoundException("User not found"));
        boolean alreadyVendor=user.getRoles().stream()
                .anyMatch(r->r.getRoleName().equals(RoleType.ROLE_VENDOR.name()));
        if(alreadyVendor) return;

        Role vendorRole = roleRepository
                .findByRoleName(RoleType.ROLE_VENDOR.name())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Vendor role not found"));
        user.getRoles().add(vendorRole);
    }
}
