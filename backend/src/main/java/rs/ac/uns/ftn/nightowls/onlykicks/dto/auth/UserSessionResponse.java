package rs.ac.uns.ftn.nightowls.onlykicks.dto.auth;

import rs.ac.uns.ftn.nightowls.onlykicks.domain.entities.User;
import rs.ac.uns.ftn.nightowls.onlykicks.domain.enums.UserRole;

import java.util.UUID;

public record UserSessionResponse(UUID id, String firstName, String lastName, String email, UserRole role) {
    public static UserSessionResponse from(User user) {
        return new UserSessionResponse(user.getId(), user.getFirstName(), user.getLastName(), user.getEmail(), user.getRole());
    }
}
