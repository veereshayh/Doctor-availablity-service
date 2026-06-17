package com.doctoravailability.auth.client;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * Converts patient-service discovery, timeout, or circuit-breaker failures
 * into explicit errors that the registration Saga can handle.
 */
@Component
public class PatientServiceClientFallback implements PatientServiceClient {

	/** Fails the forward Saga step when patient-service cannot create a profile. */
	@Override
	public PatientProfileResponse createPatientProfileResponse(String sagaId, String internalServiceToken,
			PatientProfileRequest request) {
		throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
				"patient-service is temporarily unavailable. Please try patient registration again shortly.");
	}

	/** Marks compensation retryable when patient-service is temporarily unavailable. */
	@Override
	public void compensatePatientProfile(String sagaId, Long profileId, String internalServiceToken) {
		throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
				"patient-service is temporarily unavailable for registration compensation");
	}
}
