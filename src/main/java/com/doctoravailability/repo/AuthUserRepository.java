package com.doctoravailability.repo;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.doctoravailability.model.AuthUser;
import com.doctoravailability.model.DoctorVerificationStatus;
import com.doctoravailability.model.UserRole;

@Repository
public interface AuthUserRepository extends JpaRepository<AuthUser, Long> {

	Optional<AuthUser> findByUsername(String username);

	boolean existsByUsername(String username);

	boolean existsByRole(UserRole role);

	boolean existsByDoctorId(Long doctorId);

	boolean existsByPatientId(Long patientId);

	List<AuthUser> findByRoleIn(Collection<UserRole> roles);

	List<AuthUser> findByRoleAndDoctorVerificationStatusOrderByIdAsc(UserRole role,
			DoctorVerificationStatus doctorVerificationStatus);
}
