package com.majid.ecommerce.identity.service;

import com.majid.ecommerce.identity.config.HmacConfig;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

@Component

public class OtpHasher {

    private static final String ALGORITHM = "HmacSHA256";
    private final SecretKeySpec keySpec;
    private final HmacConfig hmacConfig;

    public OtpHasher(HmacConfig hmacConfig) {
        if (hmacConfig.HmacConfig() == null || hmacConfig.HmacConfig().length() < 32) {
            throw new IllegalStateException("app.otp.hmac-secret must be at least 32 characters");
        }
        this.keySpec = new SecretKeySpec(hmacConfig.HmacConfig().getBytes(StandardCharsets.UTF_8), ALGORITHM);
        this.hmacConfig=hmacConfig;
    }

    public String hash(Long userId, String otpType, String otp) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(keySpec);
            String message = userId + ":" + otpType + ":" + otp;
            return HexFormat.of().formatHex(mac.doFinal(message.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to hash OTP", e);
        }
    }

    public boolean matches(Long userId, String otpType, String submittedOtp, String storedHash) {
        String candidate = hash(userId, otpType, submittedOtp);
        return MessageDigest.isEqual(
                candidate.getBytes(StandardCharsets.UTF_8),
                storedHash.getBytes(StandardCharsets.UTF_8));
    }
}