package rs.ac.uns.ftn.nightowls.onlykicks.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.nightowls.onlykicks.domain.entities.ActivationToken;

import java.util.Optional;
import java.util.UUID;

public interface ActivationTokenRepository extends JpaRepository<ActivationToken, UUID> {
    Optional<ActivationToken> findByTokenHash(String tokenHash);
}
