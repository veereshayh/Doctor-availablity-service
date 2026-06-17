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
 * doctor profile participant.
 */
@FeignClient(name = "doctor-service", url = "${services.doctor.url:}", fallback = DoctorServiceClientFallback.class)
public interface DoctorServiceClient {

	/** Creates an idempotent doctor profile associated with the supplied Saga. */
	@PostMapping("/internal/registration-sagas/{sagaId}/doctor-profile")
	DoctorProfileResponse createDoctorProfileResponse(@PathVariable String sagaId,
			@RequestHeader("X-Internal-Service-Token") String internalServiceToken,
			@RequestBody DoctorProfileRequest request);

	/** Compensates profile creation; repeated calls safely succeed when already deleted. */
	@DeleteMapping("/internal/registration-sagas/{sagaId}/doctor-profile/{profileId}")
	void compensateDoctorProfile(@PathVariable String sagaId, @PathVariable Long profileId,
			@RequestHeader("X-Internal-Service-Token") String internalServiceToken);

	/**
	 * Maps the public registration DTO to the smaller doctor-service contract
	 * and verifies that the participant returned a usable identifier.
	 */
	default Long createDoctorProfile(AuthRegisterRequest request, String sagaId, String internalServiceToken) {
		try {
			DoctorProfileResponse response = createDoctorProfileResponse(sagaId, internalServiceToken,
					new DoctorProfileRequest(
					request.getDoctorName(),
					request.getSpecilazation(),
					request.getHospitalName(),
					request.getCity(),
					request.getHospitalId()));
			if (response == null || response.id() == null) {
				throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
						"doctor-service did not return a doctor id");
			}
			return response.id();
		} catch (FeignException exception) {
			int status = exception.status() > 0 ? exception.status() : HttpStatus.BAD_GATEWAY.value();
			throw new ResponseStatusException(HttpStatus.valueOf(status),
					"doctor-service rejected doctor profile creation", exception);
		}
	}
}
