package com.doctoravailability.auth.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.doctoravailability.auth.model.AuthUser;
import com.doctoravailability.auth.model.DoctorVerificationStatus;
import com.doctoravailability.auth.model.UserRole;

public interface AuthUserRepository extends JpaRepository<AuthUser, Long> {

	Optional<AuthUser> findByUsername(String username);

	boolean existsByUsername(String username);

	Page<AuthUser> findByRole(UserRole role, Pageable pageable);

	List<AuthUser> findByRoleAndDoctorVerificationStatusOrderByIdAsc(UserRole role,
			DoctorVerificationStatus doctorVerificationStatus);

	List<AuthUser> findByRoleOrderByIdAsc(UserRole role);

	long countByRole(UserRole role);

	long countByEnabled(boolean enabled);

	long countByRoleAndDoctorVerificationStatus(UserRole role, DoctorVerificationStatus doctorVerificationStatus);
}
