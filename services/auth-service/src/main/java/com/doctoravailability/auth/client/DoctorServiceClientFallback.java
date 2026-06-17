package com.doctoravailability.auth.client;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * Converts doctor-service discovery, timeout, or circuit-breaker failures into
 * clear registration errors while preserving the Saga for compensation.
 */
@Component
public class DoctorServiceClientFallback implements DoctorServiceClient {

	/** Fails the forward Saga step when doctor-service cannot create a profile. */
	@Override
	public DoctorProfileResponse createDoctorProfileResponse(String sagaId, String internalServiceToken,
			DoctorProfileRequest request) {
		throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
				"doctor-service is temporarily unavailable. Please try doctor registration again shortly.");
	}

	/** Marks compensation retryable when doctor-service is temporarily unavailable. */
	@Override
	public void compensateDoctorProfile(String sagaId, Long profileId, String internalServiceToken) {
		throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
				"doctor-service is temporarily unavailable for registration compensation");
	}
}
