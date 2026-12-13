package com.majid.ecommerce.identity.service;

import com.majid.ecommerce.identity.config.JwtConfig;
import com.majid.ecommerce.identity.api.CustomUserPrincipal;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JwtService {
    private final JwtConfig jwtConfig;
    private final SecretKey jwtSigningKey;

    public String generateAccessToken(CustomUserPrincipal user) {
        return generateToken(user, jwtConfig.accessTokenExpiration(), "access");
    }

    public String generateRefreshToken(CustomUserPrincipal user) {
        return generateToken(user, jwtConfig.refreshTokenExpiration(), "refresh");
    }

    private String generateToken(CustomUserPrincipal p, long tokenExpiration, String tokenType) {
        List<String> roles = p.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return Jwts.builder().subject(p.getUserId().toString())
                .claim("email", p.getEmail())
                .claim("token_type", tokenType)
                .claim("role", roles)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000 * tokenExpiration))
                .signWith(jwtSigningKey)
                .compact();
    }


    public Long validateRefreshTokenAndGetUserId(String refreshToken) {
        Claims claims = parseRefreshToken(refreshToken);
        return getUserId(claims);
    }



    public Claims parseAccessToken(String token) {
      return  parseToken(token,"access");
    }
    public Claims parseRefreshToken(String token){
        return parseToken(token,"refresh");
    }
    public Claims parseToken(String token, String expectedTokenType) {
        Claims claims = getClaims(token);
        if (!expectedTokenType.equals(claims.get("token_type", String.class))) {
            throw new JwtException("Invalid token type");
        }
        return claims;
    }

    private Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(jwtSigningKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public List<GrantedAuthority> getAuthorities(Claims claims) {
        List<?> roles = claims.get("role", List.class);

        return roles.stream()
                .<GrantedAuthority>map(r -> new SimpleGrantedAuthority(String.valueOf(r)))
                .toList();
    }
    public Long getUserId(Claims claims) {
        return Long.valueOf(claims.getSubject());
    }
    public String getUserEmail(Claims claims){
        return claims.get("email",String.class);
    }


}
