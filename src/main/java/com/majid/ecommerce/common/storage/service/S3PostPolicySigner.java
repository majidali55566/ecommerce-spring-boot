package com.majid.ecommerce.common.storage.service;


import com.majid.ecommerce.common.storage.api.PresignedPostUpload;
import com.majid.ecommerce.common.storage.config.StorageProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.AwsSessionCredentials;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class S3PostPolicySigner {

    private static final String ALGORITHM = "AWS4-HMAC-SHA256";
    private static final String SUCCESS_STATUS = "201";

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd").withZone(ZoneOffset.UTC);


    private static final DateTimeFormatter AMZ_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC);

    private final AwsCredentialsProvider credentialsProvider;
    private final StorageProperties storageProperties;
    private final tools.jackson.databind.ObjectMapper objectMapper;

    public PresignedPostUpload createPresignedPost(String objectKey, String contentType) {
        AwsCredentials credentials = credentialsProvider.resolveCredentials();

        String bucket = storageProperties.bucket();
        String region = storageProperties.region();
        long expiresIn = storageProperties.uploadExpirationSeconds();

        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        String dateStamp = DATE_FORMAT.format(now);
        String amzDate = AMZ_DATE_FORMAT.format(now);
        String expiration = DateTimeFormatter.ISO_INSTANT.format(now.plusSeconds(expiresIn));

        String credential = credentials.accessKeyId()
                + "/" + dateStamp
                + "/" + region
                + "/s3/aws4_request";

        List<Object> conditions = new ArrayList<>();
        conditions.add(Map.of("bucket", bucket));
        conditions.add(Map.of("key", objectKey));
        conditions.add(Map.of("Content-Type", contentType));
        conditions.add(List.of("content-length-range", 1L, storageProperties.maxImageSizeBytes()));
        conditions.add(Map.of("success_action_status", SUCCESS_STATUS));
        conditions.add(Map.of("x-amz-algorithm", ALGORITHM));
        conditions.add(Map.of("x-amz-credential", credential));
        conditions.add(Map.of("x-amz-date", amzDate));

        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("key", objectKey);
        fields.put("Content-Type", contentType);
        fields.put("success_action_status", SUCCESS_STATUS);
        fields.put("x-amz-algorithm", ALGORITHM);
        fields.put("x-amz-credential", credential);
        fields.put("x-amz-date", amzDate);

        if (credentials instanceof AwsSessionCredentials session) {
            conditions.add(Map.of("x-amz-security-token", session.sessionToken()));
            fields.put("x-amz-security-token", session.sessionToken());
        }

        String policyJson = toJson(Map.of(
                "expiration", expiration,
                "conditions", conditions
        ));
        String policy = Base64.getEncoder().encodeToString(policyJson.getBytes(StandardCharsets.UTF_8));

        byte[] kDate = hmac(("AWS4" + credentials.secretAccessKey()).getBytes(StandardCharsets.UTF_8), dateStamp);
        byte[] kRegion = hmac(kDate, region);
        byte[] kService = hmac(kRegion, "s3");
        byte[] kSigning = hmac(kService, "aws4_request");
        String signature = HexFormat.of().formatHex(hmac(kSigning, policy));

        fields.put("policy", policy);
        fields.put("x-amz-signature", signature);

        String uploadUrl = "https://" + bucket + ".s3." + region + ".amazonaws.com/";

        return new PresignedPostUpload(objectKey,uploadUrl, fields, expiresIn);
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (tools.jackson.core.JacksonException exception) {
            throw new IllegalStateException("Unable to serialize POST policy", exception);
        }
    }

    private static byte[] hmac(byte[] key, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Unable to sign S3 POST policy", exception);
        }
    }
}