// @pca:start
// @id(backend.identity.jwt_service)
// @kind(service)
// @limit(lines: 160)
// @contract(generateToken, generateRefreshToken, verifyToken, verifyAccessToken, verifyRefreshToken, getAccessExpirationSeconds)
// @desc(Servicio de emision y verificacion criptografica de tokens JWT estandar RFC 7519 firmados con HMAC-SHA256)
// @pca:end
package cl.duoc.iberomuseos.identity.service;

import cl.duoc.iberomuseos.identity.model.UserEntity;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class JwtService {

    private static final String HMAC_ALG = "HmacSHA256";

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${jwt.secret:CremeCo_Pasteleria_JWT_Secret_Key_2026_HS256_Secure!}")
    private String jwtSecret;

    @Value("${jwt.access-expiration-seconds:900}")
    private long accessExpirationSeconds;

    @Value("${jwt.refresh-expiration-seconds:604800}")
    private long refreshExpirationSeconds;

    public long getAccessExpirationSeconds() {
        return accessExpirationSeconds;
    }

    public String generateToken(UserEntity user) {
        return buildSignedToken(user, "ACCESS", accessExpirationSeconds, false);
    }

    public String generateRefreshToken(UserEntity user) {
        return buildSignedToken(user, "REFRESH", refreshExpirationSeconds, true);
    }

    private String buildSignedToken(UserEntity user, String tokenType, long ttlSeconds, boolean includeJti) {
        try {
            Map<String, Object> header = new LinkedHashMap<>();
            header.put("alg", "HS256");
            header.put("typ", "JWT");

            long now = Instant.now().getEpochSecond();
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("sub", user.getEmail());
            payload.put("email", user.getEmail());
            payload.put("userId", user.getId());
            payload.put("rol", user.getRol());
            payload.put("nombre", user.getNombre());
            payload.put("tokenType", tokenType);
            if (includeJti) {
                payload.put("jti", UUID.randomUUID().toString());
            }
            payload.put("iat", now);
            payload.put("exp", now + ttlSeconds);

            String encodedHeader = base64UrlEncode(objectMapper.writeValueAsBytes(header));
            String encodedPayload = base64UrlEncode(objectMapper.writeValueAsBytes(payload));
            String signingInput = encodedHeader + "." + encodedPayload;
            String signature = signHmacSha256(signingInput);

            return signingInput + "." + signature;
        } catch (Exception e) {
            log.error("Error al generar token JWT HMAC-SHA256: {}", e.getMessage(), e);
            throw new IllegalStateException("No se pudo generar el token JWT", e);
        }
    }

    public Optional<Map<String, Object>> verifyAccessToken(String rawToken) {
        return verifyToken(rawToken).filter(claims -> {
            Object type = claims.get("tokenType");
            return type == null || "ACCESS".equalsIgnoreCase(type.toString());
        });
    }

    public Optional<Map<String, Object>> verifyRefreshToken(String rawToken) {
        return verifyToken(rawToken).filter(claims -> {
            Object type = claims.get("tokenType");
            return type != null && "REFRESH".equalsIgnoreCase(type.toString());
        });
    }

    public Optional<Map<String, Object>> verifyToken(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return Optional.empty();
        }
        String token = rawToken.trim();
        if (token.regionMatches(true, 0, "Bearer ", 0, 7)) {
            token = token.substring(7).trim();
        }

        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            return Optional.empty();
        }

        try {
            String signingInput = parts[0] + "." + parts[1];
            String expectedSignature = signHmacSha256(signingInput);

            if (!MessageDigest.isEqual(
                    expectedSignature.getBytes(StandardCharsets.UTF_8),
                    parts[2].getBytes(StandardCharsets.UTF_8))) {
                return Optional.empty();
            }

            byte[] payloadBytes = Base64.getUrlDecoder().decode(parts[1]);
            Map<String, Object> claims = objectMapper.readValue(
                    payloadBytes, new TypeReference<Map<String, Object>>() {});

            Object expObj = claims.get("exp");
            if (expObj instanceof Number expNum) {
                long exp = expNum.longValue();
                if (Instant.now().getEpochSecond() > exp) {
                    return Optional.empty();
                }
            }

            return Optional.of(claims);
        } catch (Exception e) {
            log.warn("Token JWT invÃ¡lido o malformado: {}", e.getMessage());
            return Optional.empty();
        }
    }

    private String signHmacSha256(String data) throws Exception {
        Mac mac = Mac.getInstance(HMAC_ALG);
        SecretKeySpec keySpec = new SecretKeySpec(jwtSecret.getBytes(StandardCharsets.UTF_8), HMAC_ALG);
        mac.init(keySpec);
        byte[] rawHmac = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return base64UrlEncode(rawHmac);
    }

    private String base64UrlEncode(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
