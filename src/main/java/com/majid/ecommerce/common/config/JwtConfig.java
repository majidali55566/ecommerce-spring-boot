package com.majid.ecommerce.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "spring.jwt")
public record JwtConfig(
        String secret,
        long  accessTokenExpiration,
        long refreshTokenExpiration
) {
}