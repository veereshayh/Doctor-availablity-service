package com.doctoravailability.auth.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.auth.dto.AuthRegisterRequest;

import feign.FeignException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * Eureka-backed Feign client used by the registration Saga to manage the
 * patient profile participant.
 */
@FeignClient(name = "patient-service", url = "${services.patient.url:}", fallback = PatientServiceClientFallback.class)
public interface PatientServiceClient {

	/** Creates an idempotent patient profile associated with the supplied Saga. */
	@PostMapping("/internal/registration-sagas/{sagaId}/patient-profile")
	PatientProfileResponse createPatientProfileResponse(@PathVariable String sagaId,
			@RequestHeader("X-Internal-Service-Token") String internalServiceToken,
			@RequestBody PatientProfileRequest request);

	/** Compensates profile creation; repeated calls safely succeed when already deleted. */
	@DeleteMapping("/internal/registration-sagas/{sagaId}/patient-profile/{profileId}")
	void compensatePatientProfile(@PathVariable String sagaId, @PathVariable Long profileId,
			@RequestHeader("X-Internal-Service-Token") String internalServiceToken);

	/**
	 * Maps the public registration DTO to the patient-service contract and
	 * rejects an incomplete downstream response.
	 */
	default Long createPatientProfile(AuthRegisterRequest request, String sagaId, String internalServiceToken) {
		try {
			PatientProfileResponse response = createPatientProfileResponse(sagaId, internalServiceToken,
					new PatientProfileRequest(
					request.getPatientName(),
					request.getMobileNumber(),
					request.getEmail(),
					request.getCity(),
					request.getPreferredNotificationType(),
					Boolean.TRUE.equals(request.getNotificationEnabled())));
			if (response == null || response.id() == null) {
				throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
						"patient-service did not return a patient id");
			}
			return response.id();
		} catch (FeignException exception) {
			int status = exception.status() > 0 ? exception.status() : HttpStatus.BAD_GATEWAY.value();
			throw new ResponseStatusException(HttpStatus.valueOf(status),
					"patient-service rejected patient profile creation", exception);
		}
	}
}
