package rs.ac.uns.ftn.nightowls.onlykicks.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record ActivationRequest(@NotBlank String token) {
}
