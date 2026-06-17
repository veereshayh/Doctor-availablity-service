package com.doctoravailability.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.doctoravailability.model.RefreshToken;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

	Optional<RefreshToken> findByToken(String token);

	Optional<RefreshToken> findByTokenAndRevokedFalse(String token);

	List<RefreshToken> findByUsernameAndRevokedFalse(String username);

	List<RefreshToken> findByUsernameAndRevokedFalseOrderByCreatedAtDesc(String username);

	Optional<RefreshToken> findByIdAndUsernameAndRevokedFalse(Long id, String username);
}
