package com.doctoravailability.auth;

import java.time.LocalDateTime;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.auth.dto.AdminUserDto;
import com.doctoravailability.auth.dto.AdminUserPageDto;
import com.doctoravailability.auth.dto.AdminUserStatsDto;
import com.doctoravailability.auth.dto.DoctorVerificationDecisionRequest;
import com.doctoravailability.auth.dto.DoctorVerificationReviewDto;
import com.doctoravailability.auth.dto.UserEnabledRequest;
import com.doctoravailability.auth.model.AuthUser;
import com.doctoravailability.auth.model.DoctorVerificationStatus;
import com.doctoravailability.auth.model.UserRole;
import com.doctoravailability.auth.repo.AuthUserRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/internal/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AuthAdminController {

	private final AuthUserRepository authUserRepository;

	public AuthAdminController(AuthUserRepository authUserRepository) {
		this.authUserRepository = authUserRepository;
	}

	@GetMapping("/users")
	public ResponseEntity<AdminUserPageDto> findUsers(@RequestParam(required = false) String role,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
		PageRequest pageRequest = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 100));
		Page<AuthUser> users = parseOptionalRole(role) == null ? authUserRepository.findAll(pageRequest)
				: authUserRepository.findByRole(parseOptionalRole(role), pageRequest);
		return ResponseEntity.ok(new AdminUserPageDto(users.getContent().stream().map(this::toAdminUserDto).toList(),
				users.getTotalElements(), users.getTotalPages(), users.getNumber(), users.getSize()));
	}

	@GetMapping("/users/stats")
	public ResponseEntity<AdminUserStatsDto> getUserStats() {
		long totalUsers = authUserRepository.count();
		return ResponseEntity.ok(new AdminUserStatsDto(totalUsers, authUserRepository.countByRole(UserRole.DOCTOR),
				authUserRepository.countByRole(UserRole.PATIENT), authUserRepository.countByRole(UserRole.ADMIN),
				authUserRepository.countByEnabled(true), authUserRepository.countByEnabled(false),
				authUserRepository.countByRoleAndDoctorVerificationStatus(UserRole.DOCTOR,
						DoctorVerificationStatus.PENDING),
				authUserRepository.countByRoleAndDoctorVerificationStatus(UserRole.DOCTOR,
						DoctorVerificationStatus.APPROVED),
				authUserRepository.countByRoleAndDoctorVerificationStatus(UserRole.DOCTOR,
						DoctorVerificationStatus.REJECTED)));
	}

	@PatchMapping("/users/{id}/enabled")
	public ResponseEntity<AdminUserDto> updateUserEnabled(@PathVariable Long id,
			@Valid @RequestBody UserEnabledRequest request) {
		AuthUser user = requireUser(id);
		user.setEnabled(request.enabled());
		return ResponseEntity.ok(toAdminUserDto(authUserRepository.save(user)));
	}

	@GetMapping("/doctors/pending-verification")
	public ResponseEntity<List<DoctorVerificationReviewDto>> findPendingDoctorVerifications() {
		return ResponseEntity.ok(authUserRepository
				.findByRoleAndDoctorVerificationStatusOrderByIdAsc(UserRole.DOCTOR, DoctorVerificationStatus.PENDING)
				.stream().map(this::toDoctorVerificationReviewDto).toList());
	}

	@GetMapping("/doctors/verification")
	public ResponseEntity<List<DoctorVerificationReviewDto>> findDoctorVerifications(
			@RequestParam(required = false) String status) {
		DoctorVerificationStatus parsedStatus = parseOptionalVerificationStatus(status);
		List<AuthUser> users = parsedStatus == null ? authUserRepository.findByRoleOrderByIdAsc(UserRole.DOCTOR)
				: authUserRepository.findByRoleAndDoctorVerificationStatusOrderByIdAsc(UserRole.DOCTOR, parsedStatus);
		return ResponseEntity.ok(users.stream().map(this::toDoctorVerificationReviewDto).toList());
	}

	@PostMapping("/doctors/{authUserId}/approve")
	public ResponseEntity<DoctorVerificationReviewDto> approveDoctor(@PathVariable Long authUserId,
			@Valid @RequestBody(required = false) DoctorVerificationDecisionRequest request, Authentication authentication) {
		AuthUser user = requireDoctorUser(authUserId);
		user.setDoctorVerified(true);
		user.setDoctorVerificationStatus(DoctorVerificationStatus.APPROVED);
		user.setDoctorVerificationNotes(normalizeNotes(request, "Doctor certificate approved."));
		user.setDoctorVerifiedAt(LocalDateTime.now());
		user.setDoctorVerifiedBy(authentication != null ? authentication.getName() : "admin-service");
		return ResponseEntity.ok(toDoctorVerificationReviewDto(authUserRepository.save(user)));
	}

	@GetMapping("/doctors/{authUserId}/certificate")
	public ResponseEntity<Resource> downloadDoctorCertificate(@PathVariable Long authUserId) {
		AuthUser user = requireDoctorUser(authUserId);
		if (user.getDoctorCertificateStoragePath() == null || user.getDoctorCertificateStoragePath().isBlank()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor certificate not found");
		}
		try {
			Path path = Path.of(user.getDoctorCertificateStoragePath()).normalize();
			if (!Files.exists(path)) {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor certificate file not found");
			}
			Resource resource = new UrlResource(path.toUri());
			if (!resource.exists() || !resource.isReadable()) {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor certificate file is not readable");
			}
			String fileName = user.getDoctorCertificateFileName() != null ? user.getDoctorCertificateFileName()
					: "doctor-certificate";
			return ResponseEntity.ok()
					.contentType(MediaType.APPLICATION_OCTET_STREAM)
					.header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
					.body(resource);
		} catch (java.net.MalformedURLException exception) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Unable to load doctor certificate",
					exception);
		}
	}

	@PostMapping("/doctors/{authUserId}/reject")
	public ResponseEntity<DoctorVerificationReviewDto> rejectDoctor(@PathVariable Long authUserId,
			@Valid @RequestBody(required = false) DoctorVerificationDecisionRequest request, Authentication authentication) {
		AuthUser user = requireDoctorUser(authUserId);
		user.setDoctorVerified(false);
		user.setDoctorVerificationStatus(DoctorVerificationStatus.REJECTED);
		user.setDoctorVerificationNotes(normalizeNotes(request, "Doctor certificate rejected. Please contact admin."));
		user.setDoctorVerifiedAt(LocalDateTime.now());
		user.setDoctorVerifiedBy(authentication != null ? authentication.getName() : "admin-service");
		return ResponseEntity.ok(toDoctorVerificationReviewDto(authUserRepository.save(user)));
	}

	private AuthUser requireUser(Long id) {
		return authUserRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User account not found"));
	}

	private AuthUser requireDoctorUser(Long id) {
		AuthUser user = requireUser(id);
		if (user.getRole() != UserRole.DOCTOR) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selected account is not a doctor account");
		}
		return user;
	}

	private UserRole parseOptionalRole(String role) {
		if (role == null || role.isBlank()) {
			return null;
		}
		try {
			return UserRole.valueOf(role.trim().toUpperCase());
		} catch (IllegalArgumentException exception) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "role must be ADMIN, DOCTOR, or PATIENT");
		}
	}

	private DoctorVerificationStatus parseOptionalVerificationStatus(String status) {
		if (status == null || status.isBlank()) {
			return null;
		}
		try {
			return DoctorVerificationStatus.valueOf(status.trim().toUpperCase());
		} catch (IllegalArgumentException exception) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"status must be PENDING, APPROVED, or REJECTED");
		}
	}

	private AdminUserDto toAdminUserDto(AuthUser user) {
		return new AdminUserDto(user.getId(), user.getUsername(), user.getRole().name(), user.getDoctorId(),
				user.getPatientId(), user.isEnabled(), user.isDoctorVerified(),
				user.getDoctorVerificationStatus() != null ? user.getDoctorVerificationStatus().name() : null,
				user.getDoctorCertificateFileName(), user.getDoctorVerificationNotes(), user.getDoctorVerifiedAt(),
				user.getDoctorVerifiedBy());
	}

	private DoctorVerificationReviewDto toDoctorVerificationReviewDto(AuthUser user) {
		return new DoctorVerificationReviewDto(user.getId(), user.getDoctorId(), user.getUsername(), null, null, null,
				user.getDoctorVerificationStatus() != null ? user.getDoctorVerificationStatus().name() : null,
				user.isDoctorVerified(), user.getDoctorCertificateFileName(), user.getDoctorVerificationNotes(),
				user.getDoctorVerifiedAt(), user.getDoctorVerifiedBy());
	}

	private String normalizeNotes(DoctorVerificationDecisionRequest request, String fallback) {
		if (request == null || request.verificationNotes() == null || request.verificationNotes().isBlank()) {
			return fallback;
		}
		return request.verificationNotes().trim();
	}
}
