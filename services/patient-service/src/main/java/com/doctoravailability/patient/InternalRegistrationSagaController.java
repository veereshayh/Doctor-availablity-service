package com.doctoravailability.patient;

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
import com.doctoravailability.patient.dto.PatientRequestDto;
import com.doctoravailability.patient.dto.PatientResponseDto;
import com.doctoravailability.patient.service.PatientService;

import jakarta.validation.Valid;

/**
 * Internal patient-service participant API for the registration Saga.
 *
 * <p>The shared internal token prevents browsers and unrelated services from
 * invoking profile creation or compensating deletion directly.</p>
 */
@RestController
@RequestMapping("/internal/registration-sagas")
public class InternalRegistrationSagaController {

	/** Business service that owns patient profile persistence. */
	private final PatientService patientService;
	/** Expected credential for trusted service-to-service calls. */
	private final String internalServiceToken;

	public InternalRegistrationSagaController(PatientService patientService,
			@Value("${app.internal-service-token}") String internalServiceToken) {
		this.patientService = patientService;
		this.internalServiceToken = internalServiceToken;
	}

	/** Creates or returns the patient profile associated with a Saga ID. */
	@PostMapping("/{sagaId}/patient-profile")
	public ResponseEntity<PatientResponseDto> createProfile(@PathVariable String sagaId,
			@RequestHeader(InternalServiceTokenVerifier.HEADER_NAME) String providedToken,
			@Valid @RequestBody PatientRequestDto request) {
		InternalServiceTokenVerifier.verify(internalServiceToken, providedToken);
		return ResponseEntity.ok(ApiMapper.toPatientResponse(patientService.addRegistrationPatient(request, sagaId)));
	}

	/** Safely removes only the patient profile owned by the supplied Saga. */
	@DeleteMapping("/{sagaId}/patient-profile/{patientId}")
	public ResponseEntity<Void> compensateProfile(@PathVariable String sagaId, @PathVariable Long patientId,
			@RequestHeader(InternalServiceTokenVerifier.HEADER_NAME) String providedToken) {
		InternalServiceTokenVerifier.verify(internalServiceToken, providedToken);
		patientService.compensateRegistrationPatient(sagaId, patientId);
		return ResponseEntity.noContent().build();
	}
}
