package com.majid.ecommerce.common.entity;

import com.majid.ecommerce.identity.entity.User;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class CustomUserPrincipal implements UserDetails {
    private final Long userId;
    private final String email;
    private final String passwordHash;
    private final boolean isVerified;
    private final Collection<? extends GrantedAuthority> authorities;

    private CustomUserPrincipal(Long userId, String email, String passwordHash, boolean isVerified, Collection<? extends GrantedAuthority> authorities) {
        this.userId = userId;
        this.email = email;
        this.passwordHash = passwordHash;
        this.isVerified = isVerified;
        this.authorities = authorities;
    }

    public static CustomUserPrincipal from (User user){
        var authorities=user.getRoles()
                .stream().<GrantedAuthority>map((r)->new SimpleGrantedAuthority(r.getRoleName())).toList();
        return new CustomUserPrincipal(
                user.getUserId(),
                user.getEmail(),
                user.getPassword(),
                user.getIsVerified(),
                authorities
        );
    }
    public static CustomUserPrincipal fromClaims(Long userId, String email,
                                           boolean isVerified, List<GrantedAuthority> authorities){
        return new CustomUserPrincipal(userId,email,null,isVerified,authorities);
    }


    @Override
    public @Nullable String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }
    @Override
    public boolean isEnabled(){
        return isVerified;
    }
}
