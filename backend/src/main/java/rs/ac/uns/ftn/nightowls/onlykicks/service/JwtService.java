package rs.ac.uns.ftn.nightowls.onlykicks.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import rs.ac.uns.ftn.nightowls.onlykicks.domain.enums.UserRole;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

@Service
public class JwtService {
    private final byte[] secret; private final long expirySeconds; private final ObjectMapper mapper;
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    public JwtService(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration-seconds:3600}") long expirySeconds, ObjectMapper mapper) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8); if (this.secret.length < 32) throw new IllegalStateException("JWT_SECRET must be at least 32 bytes.");
        this.expirySeconds = expirySeconds; this.mapper = mapper;
    }
    public String create(UUID userId, UserRole role) {
        try {
            String head = ENCODER.encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
            String body = ENCODER.encodeToString(mapper.writeValueAsBytes(new Claims(userId.toString(), role.name(), Instant.now().plusSeconds(expirySeconds).getEpochSecond())));
            String content = head + "." + body; return content + "." + ENCODER.encodeToString(sign(content));
        } catch (Exception exception) { throw new IllegalStateException("Could not create access token.", exception); }
    }
    public Optional<TokenClaims> read(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3 || !java.security.MessageDigest.isEqual(sign(parts[0] + "." + parts[1]), Base64.getUrlDecoder().decode(parts[2]))) return Optional.empty();
            var body = mapper.readTree(Base64.getUrlDecoder().decode(parts[1]));
            if (body.path("exp").asLong() <= Instant.now().getEpochSecond()) return Optional.empty();
            return Optional.of(new TokenClaims(UUID.fromString(body.path("sub").asText()), UserRole.valueOf(body.path("role").asText())));
        } catch (Exception ignored) { return Optional.empty(); }
    }
    private byte[] sign(String value) throws Exception { Mac mac = Mac.getInstance("HmacSHA256"); mac.init(new SecretKeySpec(secret, "HmacSHA256")); return mac.doFinal(value.getBytes(StandardCharsets.UTF_8)); }
    public long expirySeconds() { return expirySeconds; }
    private record Claims(String sub, String role, long exp) { }
    public record TokenClaims(UUID userId, UserRole role) { }
}
