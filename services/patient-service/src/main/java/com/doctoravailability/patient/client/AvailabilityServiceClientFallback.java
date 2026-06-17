package com.doctoravailability.patient.client;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.patient.client.AvailabilityServiceDtos.AvailabilitySearchRequest;
import com.doctoravailability.patient.client.AvailabilityServiceDtos.DoctorAvailabilityResponseDto;

@Component
public class AvailabilityServiceClientFallback implements AvailabilityServiceClient {

	@Override
	public DoctorAvailabilityResponseDto findAvailabilityByDoctorId(String requestId, Long doctorId,
			String availableDate) {
		throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
				"availability-service is temporarily unavailable. Please try checking doctor availability again shortly.");
	}

	@Override
	public Map<Long, DoctorAvailabilityResponseDto> findAvailableByDoctorIds(String requestId,
			AvailabilitySearchRequest request) {
		throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
				"availability-service is temporarily unavailable. Doctor availability cannot be checked right now.");
	}
}
