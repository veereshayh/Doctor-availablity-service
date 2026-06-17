package com.doctoravailability.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.model.AuthUser;
import com.doctoravailability.model.DoctorVerificationStatus;
import com.doctoravailability.model.UserRole;
import com.doctoravailability.repo.AuthUserRepository;

@Service
public class OwnershipAuthorizationService {

	@Autowired
	private AuthUserRepository authUserRepository;

	public AuthUser getCurrentAuthUser() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !authentication.isAuthenticated()
				|| authentication instanceof AnonymousAuthenticationToken) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication is required");
		}

		String username = authentication.getName();
		return authUserRepository.findByUsername(username)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user not found"));
	}

	public Long requireCurrentUserPatientId() {
		AuthUser authUser = getCurrentAuthUser();
		if (authUser.getRole() != UserRole.PATIENT) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only PATIENT role can access this resource");
		}
		if (authUser.getPatientId() == null) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No patient profile linked to this user");
		}
		return authUser.getPatientId();
	}

	public Long requireCurrentUserDoctorId() {
		AuthUser authUser = getCurrentAuthUser();
		if (authUser.getRole() != UserRole.DOCTOR) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only DOCTOR role can access this resource");
		}
		if (authUser.getDoctorId() == null) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No doctor profile linked to this user");
		}
		return authUser.getDoctorId();
	}

	public void requireVerifiedDoctorAccess() {
		AuthUser authUser = getCurrentAuthUser();
		if (authUser.getRole() != UserRole.DOCTOR) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only DOCTOR role can access this resource");
		}
		if (!authUser.isDoctorVerified() || authUser.getDoctorVerificationStatus() != DoctorVerificationStatus.APPROVED) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN,
					"Doctor account is pending certificate verification. Admin approval is required before updating schedules or profile details.");
		}
	}

	public void requirePatientOwnership(Long patientId) {
		Long currentPatientId = requireCurrentUserPatientId();
		if (!currentPatientId.equals(patientId)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only access your own patient data");
		}
	}

	public void requireDoctorOwnership(Long doctorId) {
		Long currentDoctorId = requireCurrentUserDoctorId();
		if (!currentDoctorId.equals(doctorId)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only access your own doctor data");
		}
	}
}
