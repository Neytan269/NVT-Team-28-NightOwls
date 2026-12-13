package rs.ac.uns.ftn.nightowls.onlykicks.dto.admin;

import rs.ac.uns.ftn.nightowls.onlykicks.domain.entities.User;
import rs.ac.uns.ftn.nightowls.onlykicks.domain.enums.AccountStatus;
import rs.ac.uns.ftn.nightowls.onlykicks.domain.enums.UserRole;

import java.time.Instant;
import java.util.UUID;

public record UserSummaryResponse(
        UUID id,
        String firstName,
        String lastName,
        String email,
        UserRole role,
        AccountStatus status,
        Instant createdAt
) {
    public static UserSummaryResponse from(User user) {
        return new UserSummaryResponse(user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(),
                user.getRole(), user.getAccountStatus(), user.getCreatedAt());
    }
}
