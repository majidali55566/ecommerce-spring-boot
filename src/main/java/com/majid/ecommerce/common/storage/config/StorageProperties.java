package com.majid.ecommerce.common.storage.config;


import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("spring.app.storage.s3")
public record StorageProperties(
        String bucket,
        String region,
        long maxImageSizeBytes,
        long uploadExpirationSeconds
) {
}
