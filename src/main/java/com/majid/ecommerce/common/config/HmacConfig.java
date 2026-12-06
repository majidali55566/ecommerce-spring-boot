package com.majid.ecommerce.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "spring.app.otp")
public record HmacConfig(
        String HmacConfig
) {
}
