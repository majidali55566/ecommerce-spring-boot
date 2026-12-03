package com.majid.ecommerce.common.services;

import com.majid.ecommerce.common.config.JwtConfig;
import com.majid.ecommerce.identity.dto.UserDto;
import com.majid.ecommerce.identity.entity.User;
import com.majid.ecommerce.identity.mapper.UserMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class JwtService {
    private final UserMapper userMapper;
    private final JwtConfig jwtConfig;
    private final SecretKey jwtSigningKey;



    public String generateAccessToken(User user) {
        return generateToken(user, jwtConfig.accessTokenExpiration(),"access");
    }
    public String generateRefreshToken(User user) {
        return generateToken(user, jwtConfig.refreshTokenExpiration(),"refresh");
    }


    private String generateToken( User user, long tokenExpiration,String tokenType) {
        UserDto userDto= userMapper.toDto(user);
        return Jwts.builder().subject(userDto.userId().toString())
                .claim("email", userDto.email())
                .claim("name", userDto.firstName())
                .claim("token_type",tokenType)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000 * tokenExpiration))
                .signWith(jwtSigningKey)
                .compact();
    }

    public boolean isTokenValid(String token) {
        try {
            getAccessTokenClaims(token);
            return true;
        }catch (JwtException ex){
            return false;
        }
    }

    private Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(jwtSigningKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private Claims getAccessTokenClaims(String token){
        Claims claims=getClaims(token);
        if(!claims.get("token_type",String.class).equals("access")){
            throw new JwtException("Invalid token type");
        }
        return claims;
    }

    public Long getUserIdFrom(String token){
        return  Long.valueOf(
                getClaims(token).getSubject()
        );
    }

}
