package com.doctoravailability.serviceimpl;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;
import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;

import com.doctoravailability.dto.AuthLoginRequest;
import com.doctoravailability.dto.AuthClientMetaDto;
import com.doctoravailability.dto.AuthRegisterRequest;
import com.doctoravailability.dto.AuthSessionDto;
import com.doctoravailability.dto.RefreshSessionDto;
import com.doctoravailability.model.AuthUser;
import com.doctoravailability.model.Doctor;
import com.doctoravailability.model.DoctorVerificationStatus;
import com.doctoravailability.model.Hospital;
import com.doctoravailability.model.Patient;
import com.doctoravailability.model.RefreshToken;
import com.doctoravailability.model.UserRole;
import com.doctoravailability.repo.AuthUserRepository;
import com.doctoravailability.repo.DoctorRepository;
import com.doctoravailability.repo.HospitalRepository;
import com.doctoravailability.repo.PatientRepository;
import com.doctoravailability.repo.RefreshTokenRepository;
import com.doctoravailability.security.CustomUserDetailsService;
import com.doctoravailability.security.JwtService;
import com.doctoravailability.security.AuthAuditService;
import com.doctoravailability.security.AuthSecurityService;
import com.doctoravailability.service.AuthService;
import com.doctoravailability.service.DoctorCertificateStorageService;

@Service
public class AuthServiceImpl implements AuthService {

	@Autowired
	private AuthUserRepository authUserRepository;

	@Autowired
	private DoctorRepository doctorRepository;

	@Autowired
	private PatientRepository patientRepository;

	@Autowired
	private HospitalRepository hospitalRepository;

	@Autowired
	private RefreshTokenRepository refreshTokenRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JwtService jwtService;

	@Autowired
	private CustomUserDetailsService customUserDetailsService;

	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private AuthSecurityService authSecurityService;

	@Autowired
	private AuthAuditService authAuditService;

	@Autowired
	private DoctorCertificateStorageService doctorCertificateStorageService;

	@Override
	public AuthSessionDto register(AuthRegisterRequest registerRequest, MultipartFile doctorCertificate,
			AuthClientMetaDto clientMeta) {
		if (authUserRepository.existsByUsername(registerRequest.getUsername())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "username already exists");
		}

		UserRole role = parseRole(registerRequest.getRole());
		validateRoleLink(registerRequest, role);
		Long doctorId = registerRequest.getDoctorId();
		if (role == UserRole.DOCTOR && doctorId == null) {
			doctorId = createDoctorForRegistration(registerRequest);
		}
		Long patientId = registerRequest.getPatientId();
		if (role == UserRole.PATIENT && patientId == null) {
			patientId = createPatientForRegistration(registerRequest);
		}

		AuthUser authUser = new AuthUser();
		authUser.setUsername(registerRequest.getUsername());
		authUser.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
		authUser.setRole(role);
		authUser.setDoctorId(role == UserRole.DOCTOR ? doctorId : null);
		authUser.setPatientId(role == UserRole.PATIENT ? patientId : null);
		authUser.setEnabled(true);
		if (role == UserRole.DOCTOR) {
			DoctorCertificateStorageService.StoredCertificate storedCertificate = storeDoctorCertificate(doctorCertificate);
			authUser.setDoctorVerified(false);
			authUser.setDoctorVerificationStatus(DoctorVerificationStatus.PENDING);
			authUser.setDoctorCertificateFileName(storedCertificate.originalFileName());
			authUser.setDoctorCertificateStoragePath(storedCertificate.storagePath());
			authUser.setDoctorVerificationNotes("Certificate uploaded. Waiting for admin verification.");
			authUser.setDoctorVerifiedAt(null);
			authUser.setDoctorVerifiedBy(null);
		} else {
			authUser.setDoctorVerified(true);
			authUser.setDoctorVerificationStatus(DoctorVerificationStatus.APPROVED);
		}

		authUserRepository.save(authUser);
		return createSession(authUser, clientMeta);
	}

	@Override
	public AuthSessionDto login(AuthLoginRequest loginRequest, AuthClientMetaDto clientMeta) {
		String ip = clientMeta != null ? clientMeta.getIpAddress() : null;
		try {
			authSecurityService.assertLoginNotLocked(loginRequest.getUsername(), ip);
		} catch (ResponseStatusException ex) {
			authAuditService.logLoginLocked(loginRequest.getUsername(), ip,
					authSecurityService.getRemainingLockSeconds(loginRequest.getUsername(), ip));
			throw ex;
		}

		try {
			authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
		} catch (AuthenticationException ex) {
			boolean locked = authSecurityService.recordLoginFailure(loginRequest.getUsername(), ip);
			authAuditService.logLoginFailed(loginRequest.getUsername(), ip);
			if (locked) {
				authAuditService.logLoginLocked(loginRequest.getUsername(), ip,
						authSecurityService.getRemainingLockSeconds(loginRequest.getUsername(), ip));
				throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
						"Too many failed login attempts. Try again later.");
			}
			throw ex;
		}

		AuthUser authUser = authUserRepository.findByUsername(loginRequest.getUsername())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "user not found"));
		if (!authUser.isEnabled()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "user is disabled");
		}
		authSecurityService.recordLoginSuccess(loginRequest.getUsername(), ip);
		authAuditService.logLoginSucceeded(loginRequest.getUsername(), ip);
		return createSession(authUser, clientMeta);
	}

	@Override
	public AuthSessionDto refresh(String refreshToken, AuthClientMetaDto clientMeta) {
		if (refreshToken == null || refreshToken.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "refresh token is required");
		}

		RefreshToken storedToken = refreshTokenRepository.findByToken(refreshToken)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid refresh token"));

		if (storedToken.isRevoked()) {
			handleRefreshTokenReuse(storedToken);
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "refresh token reuse detected");
		}

		if (storedToken.getExpiresAt().isBefore(LocalDateTime.now())) {
			storedToken.setRevoked(true);
			storedToken.setRevokedAt(LocalDateTime.now());
			refreshTokenRepository.save(storedToken);
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "refresh token is expired");
		}

		if (!jwtService.isParsable(refreshToken) || !jwtService.isRefreshToken(refreshToken)
				|| jwtService.isTokenExpired(refreshToken)) {
			storedToken.setRevoked(true);
			storedToken.setRevokedAt(LocalDateTime.now());
			refreshTokenRepository.save(storedToken);
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid refresh token");
		}

		String username = jwtService.extractUsername(refreshToken);
		if (!storedToken.getUsername().equals(username)) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "refresh token does not match user");
		}

		AuthUser authUser = authUserRepository.findByUsername(username)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "user not found"));
		if (!authUser.isEnabled()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "user is disabled");
		}

		storedToken.setRevoked(true);
		storedToken.setRevokedAt(LocalDateTime.now());
		storedToken.setLastUsedAt(LocalDateTime.now());
		refreshTokenRepository.save(storedToken);

		return createSession(authUser, clientMeta);
	}

	@Override
	public void logout(String refreshToken) {
		if (refreshToken == null || refreshToken.isBlank()) {
			return;
		}
		refreshTokenRepository.findByTokenAndRevokedFalse(refreshToken).ifPresent(token -> {
			token.setRevoked(true);
			token.setRevokedAt(LocalDateTime.now());
			token.setLastUsedAt(LocalDateTime.now());
			refreshTokenRepository.save(token);
		});
	}

	@Override
	public void logoutAll(String username) {
		revokeAllActiveRefreshTokens(username);
	}

	@Override
	public List<RefreshSessionDto> getActiveSessions(String username, String currentRefreshToken) {
		return refreshTokenRepository.findByUsernameAndRevokedFalseOrderByCreatedAtDesc(username).stream()
				.map(token -> new RefreshSessionDto(token.getId(), token.getCreatedAt(), token.getLastUsedAt(),
						token.getExpiresAt(), token.getIpAddress(), token.getUserAgent(),
						currentRefreshToken != null && currentRefreshToken.equals(token.getToken())))
				.collect(Collectors.toList());
	}

	@Override
	public void revokeSession(String username, Long sessionId) {
		RefreshToken token = refreshTokenRepository.findByIdAndUsernameAndRevokedFalse(sessionId, username)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "active session not found"));
		token.setRevoked(true);
		token.setRevokedAt(LocalDateTime.now());
		token.setLastUsedAt(LocalDateTime.now());
		refreshTokenRepository.save(token);
	}

	private UserRole parseRole(String roleValue) {
		try {
			return UserRole.valueOf(roleValue.trim().toUpperCase());
		} catch (Exception exception) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "role must be DOCTOR, PATIENT, or ADMIN");
		}
	}

	private void validateRoleLink(AuthRegisterRequest registerRequest, UserRole role) {
		if (role == UserRole.ADMIN) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN,
					"ADMIN registration is disabled; use admin bootstrap configuration");
		}

		if (role == UserRole.DOCTOR) {
			if (registerRequest.getDoctorId() != null) {
				if (doctorRepository.findDoctorById(registerRequest.getDoctorId()) == null) {
					throw new ResponseStatusException(HttpStatus.NOT_FOUND,
							"Doctor not found with id: " + registerRequest.getDoctorId());
				}
				if (authUserRepository.existsByDoctorId(registerRequest.getDoctorId())) {
					throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
							"This doctor already has a login account");
				}
				return;
			}
			validateNewDoctorRegistration(registerRequest);
		}

		if (role == UserRole.PATIENT) {
			if (registerRequest.getPatientId() != null) {
				if (patientRepository.findPatientById(registerRequest.getPatientId()) == null) {
					throw new ResponseStatusException(HttpStatus.NOT_FOUND,
							"Patient not found with id: " + registerRequest.getPatientId());
				}
				if (authUserRepository.existsByPatientId(registerRequest.getPatientId())) {
					throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
							"This patient already has a login account");
				}
				return;
			}
			validateNewPatientRegistration(registerRequest);
		}
	}

	private void validateNewPatientRegistration(AuthRegisterRequest registerRequest) {
		requireText(registerRequest.getPatientName(), "patientName is required for patient registration");
		requireText(registerRequest.getMobileNumber(), "mobileNumber is required for patient registration");
		requireText(registerRequest.getEmail(), "email is required for patient registration");
		requireText(registerRequest.getCity(), "city is required for patient registration");
		requireText(registerRequest.getPreferredNotificationType(),
				"preferredNotificationType is required for patient registration");
		if (patientRepository.existsByEmailIgnoreCase(registerRequest.getEmail())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email already exists");
		}
	}

	private void validateNewDoctorRegistration(AuthRegisterRequest registerRequest) {
		requireText(registerRequest.getDoctorName(), "doctorName is required for doctor registration");
		requireText(registerRequest.getHospitalName(), "hospitalName is required for doctor registration");
	}

	private DoctorCertificateStorageService.StoredCertificate storeDoctorCertificate(MultipartFile doctorCertificate) {
		try {
			return doctorCertificateStorageService.store(doctorCertificate);
		} catch (IOException exception) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
					"Unable to store doctor certificate right now");
		}
	}

	private Long createPatientForRegistration(AuthRegisterRequest registerRequest) {
		Patient patient = new Patient();
		patient.setPatientName(registerRequest.getPatientName().trim());
		patient.setMobileNumber(registerRequest.getMobileNumber().trim());
		patient.setEmail(registerRequest.getEmail().trim());
		patient.setCity(registerRequest.getCity().trim());
		patient.setPreferredNotificationType(registerRequest.getPreferredNotificationType().trim().toUpperCase());
		patient.setNotificationEnabled(registerRequest.getNotificationEnabled() == null
				|| registerRequest.getNotificationEnabled());
		return patientRepository.save(patient).getId();
	}

	private Long createDoctorForRegistration(AuthRegisterRequest registerRequest) {
		Doctor doctor = new Doctor();
		doctor.setDoctorName(registerRequest.getDoctorName().trim());
		doctor.setHospitalName(registerRequest.getHospitalName().trim());
		doctor.setSpecilazation("To be updated");

		Hospital hospital = hospitalRepository.findFirstByHospitalNameIgnoreCase(registerRequest.getHospitalName().trim());
		if (hospital != null) {
			doctor.setHospitalId(hospital.getId());
			doctor.setHospitalName(hospital.getHospitalName());
			doctor.setCity(hospital.getCity());
		} else {
			doctor.setHospitalId(null);
			doctor.setCity("To be updated");
		}

		return doctorRepository.save(doctor).getId();
	}

	private void requireText(String value, String message) {
		if (value == null || value.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
		}
	}

	private AuthSessionDto createSession(AuthUser authUser, AuthClientMetaDto clientMeta) {
		String username = authUser.getUsername();

		String accessToken = jwtService.generateAccessToken(username, authUser.getRole().name());
		String refreshToken = jwtService.generateRefreshToken(username);
		saveRefreshToken(username, refreshToken, clientMeta);

		return new AuthSessionDto(accessToken, refreshToken, username, authUser.getRole().name(),
				authUser.getDoctorId(), authUser.getPatientId(), resolveProfileDisplayName(authUser),
				resolveProfileSubtitle(authUser), authUser.isDoctorVerified(),
				authUser.getDoctorVerificationStatus() != null ? authUser.getDoctorVerificationStatus().name() : null);
	}

	private String resolveProfileDisplayName(AuthUser authUser) {
		if (authUser.getRole() == UserRole.DOCTOR && authUser.getDoctorId() != null) {
			Doctor doctor = doctorRepository.findDoctorById(authUser.getDoctorId());
			return doctor != null ? doctor.getDoctorName() : authUser.getUsername();
		}
		if (authUser.getRole() == UserRole.PATIENT && authUser.getPatientId() != null) {
			Patient patient = patientRepository.findPatientById(authUser.getPatientId());
			return patient != null ? patient.getPatientName() : authUser.getUsername();
		}
		return authUser.getUsername();
	}

	private String resolveProfileSubtitle(AuthUser authUser) {
		if (authUser.getRole() == UserRole.DOCTOR && authUser.getDoctorId() != null) {
			Doctor doctor = doctorRepository.findDoctorById(authUser.getDoctorId());
			return doctor != null ? doctor.getSpecilazation() : authUser.getRole().name();
		}
		if (authUser.getRole() == UserRole.PATIENT && authUser.getPatientId() != null) {
			Patient patient = patientRepository.findPatientById(authUser.getPatientId());
			return patient != null ? patient.getCity() : authUser.getRole().name();
		}
		return authUser.getRole().name();
	}

	private void revokeAllActiveRefreshTokens(String username) {
		List<RefreshToken> activeTokens = refreshTokenRepository.findByUsernameAndRevokedFalse(username);
		if (activeTokens.isEmpty()) {
			return;
		}
		LocalDateTime now = LocalDateTime.now();
		for (RefreshToken token : activeTokens) {
			token.setRevoked(true);
			token.setRevokedAt(now);
		}
		refreshTokenRepository.saveAll(activeTokens);
	}

	private void handleRefreshTokenReuse(RefreshToken reusedToken) {
		LocalDateTime now = LocalDateTime.now();
		if (reusedToken.getRevokedAt() == null) {
			reusedToken.setRevokedAt(now);
			reusedToken.setLastUsedAt(now);
			refreshTokenRepository.save(reusedToken);
		}
		revokeAllActiveRefreshTokens(reusedToken.getUsername());
	}

	private void saveRefreshToken(String username, String refreshToken, AuthClientMetaDto clientMeta) {
		LocalDateTime expiresAt = jwtService.extractExpiration(refreshToken).toInstant()
				.atZone(ZoneId.systemDefault()).toLocalDateTime();
		LocalDateTime now = LocalDateTime.now();
		RefreshToken refreshTokenEntity = new RefreshToken();
		refreshTokenEntity.setToken(refreshToken);
		refreshTokenEntity.setUsername(username);
		refreshTokenEntity.setExpiresAt(expiresAt);
		refreshTokenEntity.setRevoked(false);
		refreshTokenEntity.setCreatedAt(now);
		refreshTokenEntity.setLastUsedAt(now);
		refreshTokenEntity.setIpAddress(clientMeta != null ? clientMeta.getIpAddress() : null);
		refreshTokenEntity.setUserAgent(clientMeta != null ? clientMeta.getUserAgent() : null);
		refreshTokenRepository.save(refreshTokenEntity);
	}
}
