package rs.ac.uns.ftn.nightowls.onlykicks.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import rs.ac.uns.ftn.nightowls.onlykicks.domain.entities.PaymentCard;
import rs.ac.uns.ftn.nightowls.onlykicks.domain.entities.User;
import rs.ac.uns.ftn.nightowls.onlykicks.domain.enums.AccountStatus;
import rs.ac.uns.ftn.nightowls.onlykicks.domain.enums.UserRole;
import rs.ac.uns.ftn.nightowls.onlykicks.repository.UserRepository;
import java.math.BigDecimal;

@Configuration
public class DemoAccountSeeder {
    @Bean CommandLineRunner seedDemoAccounts(UserRepository users, PasswordEncoder encoder) {
        return args -> {
            seed(users, encoder, "Milan", "Jovanović", "kupac@onlykicks.demo", "Kupac2026!", "4242424242424242", UserRole.CUSTOMER);
            seed(users, encoder, "Ana", "Administrator", "admin@onlykicks.demo", "Admin2026!", "5555555555554444", UserRole.ADMIN);
        };
    }
    private void seed(UserRepository users, PasswordEncoder encoder, String first, String last, String email, String password, String cardNumber, UserRole role) {
        if (users.findByEmailIgnoreCase(email).isPresent()) return;
        User user = new User(); user.setFirstName(first); user.setLastName(last); user.setEmail(email); user.setPasswordHash(encoder.encode(password));
        user.setRole(role); user.setAccountStatus(AccountStatus.ACTIVE); user.setProfileImageKey("demo/" + role.name().toLowerCase() + ".png");
        PaymentCard card = new PaymentCard(); card.setCardNumber(cardNumber); card.setTransactionLimit(new BigDecimal("5000.00")); card.setBlocked(false); card.setUser(user); user.setPaymentCard(card);
        users.save(user);
    }
}
