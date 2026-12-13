package rs.ac.uns.ftn.nightowls.onlykicks.dto.auth;

public record LoginResponse(String accessToken, String tokenType, long expiresInSeconds, UserSessionResponse user) {
}
