package com.ezscrum.infrastructure.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/**
 * Stateless RFC 7519 HS256 JWT token issuer and validator using JDK cryptography and Jackson 3.
 */
@Component
public class JwtTokenProvider {

    private static final Logger logger = LoggerFactory.getLogger(JwtTokenProvider.class);
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String HEADER_JSON = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
    private static final String ENCODED_HEADER = Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(HEADER_JSON.getBytes(StandardCharsets.UTF_8));
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() {};

    private final JwtProperties properties;
    private final ObjectMapper objectMapper;

    public JwtTokenProvider(JwtProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public String generateToken(EzScrumUserPrincipal principal) {
        return generateToken(principal, properties.getExpirationSeconds());
    }

    public String generateToken(EzScrumUserPrincipal principal, long expirationSeconds) {
        long now = Instant.now().getEpochSecond();
        long exp = now + expirationSeconds;

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", principal.getUsername());
        payload.put("uid", principal.getAccountId());
        payload.put("admin", principal.isSystemAdmin());
        payload.put("iat", now);
        payload.put("exp", exp);
        payload.put("jti", UUID.randomUUID().toString());

        String payloadJson = objectMapper.writeValueAsString(payload);
        String encodedPayload = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));

        String signingInput = ENCODED_HEADER + "." + encodedPayload;
        String encodedSignature = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(sign(signingInput));

        return signingInput + "." + encodedSignature;
    }

    public Optional<JwtClaims> parseAndValidate(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return Optional.empty();
        }
        try {
            if (!ENCODED_HEADER.equals(parts[0])) {
                Map<String, Object> header = decodeJsonMap(parts[0]);
                if (!"HS256".equals(header.get("alg"))) {
                    return Optional.empty();
                }
            }

            String signingInput = parts[0] + "." + parts[1];
            byte[] expectedSig = sign(signingInput);
            byte[] actualSig = Base64.getUrlDecoder().decode(parts[2]);
            if (!MessageDigest.isEqual(expectedSig, actualSig)) {
                return Optional.empty();
            }

            Map<String, Object> claims = decodeJsonMap(parts[1]);
            Object subObj = claims.get("sub");
            Object uidObj = claims.get("uid");
            Object expObj = claims.get("exp");
            Object iatObj = claims.get("iat");
            if (!(subObj instanceof String username) || !(uidObj instanceof Number uidNum)
                    || !(expObj instanceof Number expNum)) {
                return Optional.empty();
            }

            long exp = expNum.longValue();
            long now = Instant.now().getEpochSecond();
            if (exp <= now) {
                return Optional.empty();
            }

            long iat = (iatObj instanceof Number iatNum) ? iatNum.longValue() : 0L;
            boolean isAdmin = Boolean.TRUE.equals(claims.get("admin"));
            return Optional.of(new JwtClaims(uidNum.longValue(), username, isAdmin, iat, exp));
        } catch (Exception ex) {
            logger.debug("Invalid JWT token: {}", ex.getMessage());
            return Optional.empty();
        }
    }

    public long getExpirationSeconds() {
        return properties.getExpirationSeconds();
    }

    private Map<String, Object> decodeJsonMap(String base64UrlSegment) {
        byte[] decoded = Base64.getUrlDecoder().decode(base64UrlSegment);
        return objectMapper.readValue(decoded, MAP_TYPE);
    }

    private byte[] sign(String signingInput) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            byte[] keyBytes = properties.getSecret().getBytes(StandardCharsets.UTF_8);
            mac.init(new SecretKeySpec(keyBytes, HMAC_ALGORITHM));
            return mac.doFinal(signingInput.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Failed to sign JWT with HmacSHA256", ex);
        }
    }
}
