package com.majid.ecommerce.identity.service;

import com.majid.ecommerce.identity.api.CustomUserPrincipal;
import com.majid.ecommerce.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        var user=  userRepository.findByEmailWithRoles(email)
                .orElseThrow(()->new UsernameNotFoundException("email not found!"));
        return CustomUserPrincipal.from(user);
    }
}
