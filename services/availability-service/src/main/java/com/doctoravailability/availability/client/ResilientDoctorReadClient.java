package com.doctoravailability.availability.client;

import org.springframework.stereotype.Component;

import com.doctoravailability.availability.client.DoctorServiceClient.DoctorResponseDto;
import com.doctoravailability.availability.client.DoctorServiceClient.HospitalResponseDto;

import io.github.resilience4j.retry.annotation.Retry;

/** Provides retry-protected, read-only access to doctor-service. */
@Component
public class ResilientDoctorReadClient {

	private final DoctorServiceClient doctorServiceClient;

	public ResilientDoctorReadClient(DoctorServiceClient doctorServiceClient) {
		this.doctorServiceClient = doctorServiceClient;
	}

	@Retry(name = "doctorReferenceRead")
	public DoctorResponseDto findDoctorById(String requestId, Long doctorId) {
		return doctorServiceClient.findDoctorById(requestId, doctorId);
	}

	@Retry(name = "doctorReferenceRead")
	public HospitalResponseDto findHospitalById(Long hospitalId) {
		return doctorServiceClient.findHospitalById(hospitalId);
	}
}
