package com.majid.ecommerce.identity.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "spring.app.otp")
public record HmacConfig(
        String HmacConfig
) {
}
