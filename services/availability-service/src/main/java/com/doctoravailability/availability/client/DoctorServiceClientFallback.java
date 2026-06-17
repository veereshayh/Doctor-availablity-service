package com.doctoravailability.availability.client;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.availability.client.DoctorServiceClient.DoctorResponseDto;
import com.doctoravailability.availability.client.DoctorServiceClient.HospitalResponseDto;

@Component
public class DoctorServiceClientFallback implements DoctorServiceClient {

	@Override
	public DoctorResponseDto findDoctorById(String requestId, Long doctorId) {
		throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
				"doctor-service is temporarily unavailable. Availability updates cannot load doctor details right now.");
	}

	@Override
	public HospitalResponseDto getHospitalById(String requestId, Long hospitalId) {
		throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
				"doctor-service is temporarily unavailable. Hospital details cannot be loaded right now.");
	}
}
