package com.doctoravailability.auth.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.auth.dto.AuthClientMetaDto;
import com.doctoravailability.auth.dto.AuthLoginRequest;
import com.doctoravailability.auth.dto.AuthRegisterRequest;
import com.doctoravailability.auth.dto.AuthSessionDto;
import com.doctoravailability.auth.dto.RefreshSessionDto;
import com.doctoravailability.auth.model.AuthUser;
import com.doctoravailability.auth.model.DoctorVerificationStatus;
import com.doctoravailability.auth.model.RefreshToken;
import com.doctoravailability.auth.model.UserRole;
import com.doctoravailability.auth.repo.AuthUserRepository;
import com.doctoravailability.auth.repo.RefreshTokenRepository;
import com.doctoravailability.auth.security.JwtService;

@Service
public class AuthServiceImpl implements AuthService {

	private final AuthUserRepository authUserRepository;
	private final RefreshTokenRepository refreshTokenRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final AuthenticationManager authenticationManager;
	private final RegistrationSagaOrchestrator registrationSagaOrchestrator;

	public AuthServiceImpl(AuthUserRepository authUserRepository, RefreshTokenRepository refreshTokenRepository,
			PasswordEncoder passwordEncoder, JwtService jwtService, AuthenticationManager authenticationManager,
			RegistrationSagaOrchestrator registrationSagaOrchestrator) {
		this.authUserRepository = authUserRepository;
		this.refreshTokenRepository = refreshTokenRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
		this.authenticationManager = authenticationManager;
		this.registrationSagaOrchestrator = registrationSagaOrchestrator;
	}

	@Override
	public AuthSessionDto register(AuthRegisterRequest registerRequest, AuthClientMetaDto clientMeta) {
		if (authUserRepository.existsByUsername(registerRequest.getUsername())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "username already exists");
		}

		UserRole role = parseRole(registerRequest.getRole());
		if (role == UserRole.ADMIN) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN,
					"ADMIN registration is disabled; use admin bootstrap configuration");
		}
		validateRegistrationProfile(registerRequest, role);

		AuthUser authUser = new AuthUser();
		authUser.setUsername(registerRequest.getUsername());
		authUser.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
		authUser.setRole(role);
		authUser.setEnabled(true);
		if (role == UserRole.DOCTOR) {
			authUser.setDoctorVerified(false);
			authUser.setDoctorVerificationStatus(DoctorVerificationStatus.PENDING);
			authUser.setDoctorVerificationNotes("Doctor profile must be verified by admin.");
		} else {
			authUser.setDoctorVerified(true);
			authUser.setDoctorVerificationStatus(DoctorVerificationStatus.APPROVED);
		}

		RegistrationSagaExecution execution = registrationSagaOrchestrator.start(registerRequest, authUser, role);
		try {
			AuthSessionDto session = createSession(execution.authUser(), clientMeta);
			registrationSagaOrchestrator.complete(execution.sagaId());
			return session;
		} catch (RuntimeException exception) {
			registrationSagaOrchestrator.compensate(execution.sagaId(), exception);
			throw exception;
		}
	}

	@Override
	public AuthSessionDto login(AuthLoginRequest loginRequest, AuthClientMetaDto clientMeta) {
		try {
			authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
		} catch (AuthenticationException ex) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid username or password", ex);
		}

		AuthUser authUser = authUserRepository.findByUsername(loginRequest.getUsername())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "user not found"));
		if (!authUser.isEnabled()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "user is disabled");
		}
		return createSession(authUser, clientMeta);
	}

	@Override
	public AuthSessionDto refresh(String refreshToken, AuthClientMetaDto clientMeta) {
		if (refreshToken == null || refreshToken.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "refresh token is required");
		}

		RefreshToken storedToken = refreshTokenRepository.findByToken(refreshToken)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid refresh token"));

		if (storedToken.isRevoked() || storedToken.getExpiresAt().isBefore(LocalDateTime.now())) {
			storedToken.setRevoked(true);
			storedToken.setRevokedAt(LocalDateTime.now());
			refreshTokenRepository.save(storedToken);
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "refresh token is expired or revoked");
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
		refreshTokenRepository.findByUsernameAndRevokedFalseOrderByCreatedAtDesc(username).forEach(token -> {
			token.setRevoked(true);
			token.setRevokedAt(LocalDateTime.now());
			token.setLastUsedAt(LocalDateTime.now());
			refreshTokenRepository.save(token);
		});
	}

	@Override
	public List<RefreshSessionDto> getActiveSessions(String username, String currentRefreshToken) {
		return refreshTokenRepository.findByUsernameAndRevokedFalseOrderByCreatedAtDesc(username).stream()
				.map(token -> new RefreshSessionDto(token.getId(), token.getCreatedAt(), token.getLastUsedAt(),
						token.getExpiresAt(), token.getIpAddress(), token.getUserAgent(),
						currentRefreshToken != null && currentRefreshToken.equals(token.getToken())))
				.toList();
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

	private AuthSessionDto createSession(AuthUser authUser, AuthClientMetaDto clientMeta) {
		String accessToken = jwtService.generateAccessToken(authUser.getUsername(), authUser.getRole().name());
		String refreshToken = jwtService.generateRefreshToken(authUser.getUsername());

		RefreshToken storedToken = new RefreshToken();
		storedToken.setToken(refreshToken);
		storedToken.setUsername(authUser.getUsername());
		storedToken.setCreatedAt(LocalDateTime.now());
		storedToken.setLastUsedAt(LocalDateTime.now());
		storedToken.setExpiresAt(jwtService.extractExpiration(refreshToken).toInstant()
				.atZone(ZoneId.systemDefault()).toLocalDateTime());
		storedToken.setRevoked(false);
		if (clientMeta != null) {
			storedToken.setIpAddress(clientMeta.ipAddress());
			storedToken.setUserAgent(clientMeta.userAgent());
		}
		refreshTokenRepository.save(storedToken);

		return new AuthSessionDto(accessToken, refreshToken, authUser.getUsername(), authUser.getRole().name(),
				authUser.getDoctorId(), authUser.getPatientId(), authUser.getUsername(), authUser.getRole().name(),
				authUser.isDoctorVerified(),
				authUser.getDoctorVerificationStatus() != null ? authUser.getDoctorVerificationStatus().name() : null);
	}

	private UserRole parseRole(String roleValue) {
		try {
			return UserRole.valueOf(roleValue.trim().toUpperCase());
		} catch (Exception exception) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "role must be DOCTOR, PATIENT, or ADMIN");
		}
	}

	private void validateRegistrationProfile(AuthRegisterRequest registerRequest, UserRole role) {
		if (role == UserRole.DOCTOR && registerRequest.getDoctorId() == null) {
			validateDoctorRegistration(registerRequest);
		}
		if (role == UserRole.PATIENT && registerRequest.getPatientId() == null) {
			validatePatientRegistration(registerRequest);
		}
	}

	private void validateDoctorRegistration(AuthRegisterRequest registerRequest) {
		if (isBlank(registerRequest.getDoctorName())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "doctorName is required for doctor registration");
		}
		if (isBlank(registerRequest.getSpecilazation())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "specilazation is required for doctor registration");
		}
		boolean hasHospitalId = registerRequest.getHospitalId() != null;
		boolean hasHospitalFields = !isBlank(registerRequest.getHospitalName()) && !isBlank(registerRequest.getCity());
		if (!hasHospitalId && !hasHospitalFields) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Either hospitalId or both hospitalName and city are required for doctor registration");
		}
	}

	private boolean isBlank(String value) {
		return value == null || value.isBlank();
	}

	private void validatePatientRegistration(AuthRegisterRequest registerRequest) {
		if (isBlank(registerRequest.getPatientName())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "patientName is required for patient registration");
		}
		if (isBlank(registerRequest.getMobileNumber())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "mobileNumber is required for patient registration");
		}
		if (isBlank(registerRequest.getEmail())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email is required for patient registration");
		}
		if (isBlank(registerRequest.getCity())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "city is required for patient registration");
		}
		if (isBlank(registerRequest.getPreferredNotificationType())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"preferredNotificationType is required for patient registration");
		}
	}
}
