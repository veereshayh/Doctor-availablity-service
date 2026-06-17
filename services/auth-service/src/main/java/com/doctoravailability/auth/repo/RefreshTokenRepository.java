package com.doctoravailability.auth.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.doctoravailability.auth.model.RefreshToken;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

	Optional<RefreshToken> findByToken(String token);

	Optional<RefreshToken> findByTokenAndRevokedFalse(String token);

	Optional<RefreshToken> findByIdAndUsernameAndRevokedFalse(Long id, String username);

	List<RefreshToken> findByUsernameAndRevokedFalseOrderByCreatedAtDesc(String username);
}
