package kr.co.wikibook.final_pr.common.auth;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import kr.co.wikibook.final_pr.user.domain.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenProvider {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String HEADER_JSON = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";

    private final ObjectMapper objectMapper;
    private final byte[] secretKey;
    private final long expirationMillis;

    public JwtTokenProvider(
            ObjectMapper objectMapper,
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-millis:86400000}") long expirationMillis
    ) {
        this.objectMapper = objectMapper;
        this.secretKey = secret.getBytes(StandardCharsets.UTF_8);
        this.expirationMillis = expirationMillis;
    }

    public String createAccessToken(User user) {
        long now = Instant.now().toEpochMilli();
        long expiresAt = now + expirationMillis;

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", String.valueOf(user.getId()));
        payload.put("userId", user.getId());
        payload.put("email", user.getEmail());
        payload.put("nickname", user.getNickname());
        payload.put("role", user.getRole().name());
        payload.put("iat", now / 1000);
        payload.put("exp", expiresAt / 1000);

        return encode(HEADER_JSON, payload);
    }

    public AuthenticatedUser parseUser(String token) {
        Map<String, Object> payload = decodePayload(token);
        Long userId = Long.valueOf(String.valueOf(payload.get("userId")));
        String email = String.valueOf(payload.get("email"));
        String nickname = String.valueOf(payload.get("nickname"));
        String role = String.valueOf(payload.get("role"));
        return new AuthenticatedUser(userId, email, nickname, role);
    }

    public Long getUserId(String token) {
        Map<String, Object> payload = decodePayload(token);
        return Long.valueOf(String.valueOf(payload.get("userId")));
    }

    public boolean isValid(String token) {
        try {
            Map<String, Object> payload = decodePayload(token);
            long exp = Long.parseLong(String.valueOf(payload.get("exp")));
            return Instant.now().getEpochSecond() < exp;
        } catch (RuntimeException exception) {
            return false;
        }
    }

    public String resolveToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith(BEARER_PREFIX)) {
            return null;
        }
        return authorizationHeader.substring(BEARER_PREFIX.length()).trim();
    }

    private String encode(String headerJson, Map<String, Object> payload) {
        try {
            String header = base64Url(headerJson.getBytes(StandardCharsets.UTF_8));
            String body = base64Url(objectMapper.writeValueAsBytes(payload));
            String signature = sign(header + "." + body);
            return header + "." + body + "." + signature;
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to create JWT", exception);
        }
    }

    private Map<String, Object> decodePayload(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                throw new IllegalArgumentException("Invalid JWT");
            }

            String signingInput = parts[0] + "." + parts[1];
            String expectedSignature = sign(signingInput);
            if (!MessageDigest.isEqual(
                    expectedSignature.getBytes(StandardCharsets.UTF_8),
                    parts[2].getBytes(StandardCharsets.UTF_8)
            )) {
                throw new IllegalArgumentException("Invalid JWT signature");
            }

            byte[] payloadBytes = Base64.getUrlDecoder().decode(parts[1]);
            Map<String, Object> payload = objectMapper.readValue(payloadBytes, new TypeReference<>() {
            });

            long exp = Long.parseLong(String.valueOf(payload.get("exp")));
            if (Instant.now().getEpochSecond() >= exp) {
                throw new IllegalArgumentException("JWT expired");
            }
            return payload;
        } catch (Exception exception) {
            throw new IllegalArgumentException("Invalid JWT", exception);
        }
    }

    private String sign(String signingInput) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secretKey, HMAC_ALGORITHM));
            return base64Url(mac.doFinal(signingInput.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to sign JWT", exception);
        }
    }

    private String base64Url(byte[] value) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value);
    }
}
