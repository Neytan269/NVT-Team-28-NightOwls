package rs.ac.uns.ftn.nightowls.onlykicks.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import rs.ac.uns.ftn.nightowls.onlykicks.domain.entities.ActivationToken;
import rs.ac.uns.ftn.nightowls.onlykicks.domain.entities.PaymentCard;
import rs.ac.uns.ftn.nightowls.onlykicks.domain.entities.User;
import rs.ac.uns.ftn.nightowls.onlykicks.domain.enums.AccountStatus;
import rs.ac.uns.ftn.nightowls.onlykicks.dto.auth.*;
import rs.ac.uns.ftn.nightowls.onlykicks.repository.ActivationTokenRepository;
import rs.ac.uns.ftn.nightowls.onlykicks.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class AuthService {
    private final UserRepository users;
    private final ActivationTokenRepository tokens;
    private final PasswordEncoder passwords;
    private final JwtService jwt;
    private final ProfileImageStorage images;
    private final String frontendUrl;
    private final SecureRandom random = new SecureRandom();
    public AuthService(UserRepository users, ActivationTokenRepository tokens, PasswordEncoder passwords, JwtService jwt, ProfileImageStorage images,
                       @Value("${app.frontend-url:http://localhost:4200}") String frontendUrl) {
        this.users = users; this.tokens = tokens; this.passwords = passwords; this.jwt = jwt; this.images = images; this.frontendUrl = frontendUrl;
    }
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = users.findByEmailIgnoreCase(request.email().trim()).orElseThrow(() -> new IllegalArgumentException("E-mail ili lozinka nisu ispravni."));
        if (!passwords.matches(request.password(), user.getPasswordHash())) throw new IllegalArgumentException("E-mail ili lozinka nisu ispravni.");
        if (user.getAccountStatus() != AccountStatus.ACTIVE) throw new IllegalArgumentException("Nalog još nije aktiviran.");
        return new LoginResponse(jwt.create(user.getId(), user.getRole()), "Bearer", jwt.expirySeconds(), session(user));
    }
    @Transactional
    public RegistrationResponse register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        User user = users.findByEmailIgnoreCase(email).orElseGet(User::new);
        if (user.getEmail() != null && user.getAccountStatus() != AccountStatus.PENDING_ACTIVATION) throw new IllegalArgumentException("Nalog sa ovom e-mail adresom već postoji.");
        MultipartFile image = request.getProfileImage();
        if (image == null || image.isEmpty()) throw new IllegalArgumentException("Profilna slika je obavezna.");
        String type = image.getContentType();
        if (!"image/jpeg".equals(type) && !"image/png".equals(type)) throw new IllegalArgumentException("Profilna slika mora biti JPG ili PNG.");
        if (image.getSize() > 5 * 1024 * 1024) throw new IllegalArgumentException("Profilna slika može biti veličine do 5 MB.");
        String newKey = images.put(image);
        String oldKey = user.getProfileImageKey();
        user.setFirstName(request.getFirstName().trim()); user.setLastName(request.getLastName().trim()); user.setEmail(email);
        user.setPasswordHash(passwords.encode(request.getPassword())); user.setAccountStatus(AccountStatus.PENDING_ACTIVATION); user.setProfileImageKey(newKey);
        PaymentCard card = user.getPaymentCard();
        if (card == null) card = new PaymentCard();
        card.setCardNumber(request.getMockCardNumber().replaceAll("[ -]", ""));
        card.setTransactionLimit(request.getTransactionLimit()); card.setBlocked(false); card.setUser(user); user.setPaymentCard(card);
        String rawToken = randomToken();
        ActivationToken token = new ActivationToken(); token.setTokenHash(hash(rawToken)); token.setExpiresAt(Instant.now().plusSeconds(1800)); token.setUser(user);
        user.getActivationTokens().removeIf(existing -> existing.getUsedAt() == null); user.getActivationTokens().add(token);
        try { users.saveAndFlush(user); } catch (RuntimeException exception) { images.delete(newKey); throw exception; }
        if (oldKey != null && !oldKey.equals(newKey)) images.delete(oldKey);
        return new RegistrationResponse(user.getEmail(), rawToken, frontendUrl + "/activate/" + rawToken, token.getExpiresAt());
    }
    @Transactional
    public ActivationResponse activate(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) throw new IllegalArgumentException("Aktivacioni token nije ispravan.");
        ActivationToken token = tokens.findByTokenHash(hash(rawToken)).orElseThrow(() -> new IllegalArgumentException("Aktivacioni link nije važeći ili je istekao."));
        Instant now = Instant.now();
        if (!token.isUsableAt(now)) throw new IllegalArgumentException("Aktivacioni link nije važeći ili je istekao.");
        token.setUsedAt(now); token.getUser().setAccountStatus(AccountStatus.ACTIVE);
        return new ActivationResponse(token.getUser().getEmail(), "Nalog je uspešno aktiviran.");
    }
    @Transactional(readOnly = true)
    public UserSessionResponse me(String userId) {
        User user = users.findById(UUID.fromString(userId)).orElseThrow(() -> new IllegalArgumentException("Korisnik ne postoji."));
        return session(user);
    }
    private UserSessionResponse session(User user) { return UserSessionResponse.from(user); }
    private String randomToken() { byte[] bytes = new byte[32]; random.nextBytes(bytes); return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes); }
    private String hash(String token) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8))); }
        catch (Exception exception) { throw new IllegalStateException(exception); }
    }
}
