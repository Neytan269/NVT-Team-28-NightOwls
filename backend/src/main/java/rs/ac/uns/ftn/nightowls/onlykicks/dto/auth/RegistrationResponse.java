package rs.ac.uns.ftn.nightowls.onlykicks.dto.auth;

import java.time.Instant;

public record RegistrationResponse(String email, String activationToken, String activationUrl, Instant expiresAt) {
}
