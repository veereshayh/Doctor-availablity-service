package com.doctoravailability.doctor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.doctoravailability.common.security.InternalServiceTokenVerifier;
import com.doctoravailability.doctor.dto.DoctorRequestDto;
import com.doctoravailability.doctor.dto.DoctorResponseDto;
import com.doctoravailability.doctor.service.DoctorService;

import jakarta.validation.Valid;

/**
 * Internal doctor-service participant API for the registration Saga.
 *
 * <p>These endpoints are called directly by auth-service, are not exposed
 * through the API gateway, and require the shared internal service token.</p>
 */
@RestController
@RequestMapping("/internal/registration-sagas")
public class InternalRegistrationSagaController {

	/** Business service that performs idempotent create and compensation operations. */
	private final DoctorService doctorService;
	/** Expected credential for trusted service-to-service calls. */
	private final String internalServiceToken;

	public InternalRegistrationSagaController(DoctorService doctorService,
			@Value("${app.internal-service-token}") String internalServiceToken) {
		this.doctorService = doctorService;
		this.internalServiceToken = internalServiceToken;
	}

	/**
	 * Creates a doctor profile once for a Saga ID and returns the same profile
	 * if auth-service retries the request.
	 */
	@PostMapping("/{sagaId}/doctor-profile")
	public ResponseEntity<DoctorResponseDto> createProfile(@PathVariable String sagaId,
			@RequestHeader(InternalServiceTokenVerifier.HEADER_NAME) String providedToken,
			@Valid @RequestBody DoctorRequestDto request) {
		InternalServiceTokenVerifier.verify(internalServiceToken, providedToken);
		return ResponseEntity.ok(ApiMapper.toDoctorResponse(doctorService.addRegistrationDoctor(request, sagaId)));
	}

	/**
	 * Deletes the profile only when its stored Saga ID matches the request.
	 * Missing profiles are treated as already compensated.
	 */
	@DeleteMapping("/{sagaId}/doctor-profile/{doctorId}")
	public ResponseEntity<Void> compensateProfile(@PathVariable String sagaId, @PathVariable Long doctorId,
			@RequestHeader(InternalServiceTokenVerifier.HEADER_NAME) String providedToken) {
		InternalServiceTokenVerifier.verify(internalServiceToken, providedToken);
		doctorService.compensateRegistrationDoctor(sagaId, doctorId);
		return ResponseEntity.noContent().build();
	}
}
