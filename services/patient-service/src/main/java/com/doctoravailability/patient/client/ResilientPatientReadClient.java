package com.doctoravailability.patient.client;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.doctoravailability.patient.client.AvailabilityServiceDtos.AvailabilitySearchRequest;
import com.doctoravailability.patient.client.AvailabilityServiceDtos.DoctorAvailabilityResponseDto;
import com.doctoravailability.patient.client.DoctorServiceDtos.DoctorResponseDto;
import com.doctoravailability.patient.client.DoctorServiceDtos.HospitalResponseDto;

import io.github.resilience4j.retry.annotation.Retry;

/**
 * Applies controlled retry behavior only to read-only doctor and availability
 * calls used by patient search.
 */
@Component
public class ResilientPatientReadClient {

	private final DoctorServiceClient doctorServiceClient;
	private final AvailabilityServiceClient availabilityServiceClient;

	public ResilientPatientReadClient(DoctorServiceClient doctorServiceClient,
			AvailabilityServiceClient availabilityServiceClient) {
		this.doctorServiceClient = doctorServiceClient;
		this.availabilityServiceClient = availabilityServiceClient;
	}

	@Retry(name = "patientSearchRead")
	public DoctorResponseDto findDoctorById(String requestId, Long doctorId) {
		return doctorServiceClient.findDoctorById(requestId, doctorId);
	}

	@Retry(name = "patientSearchRead")
	public List<DoctorResponseDto> searchDoctorsByName(String requestId, String doctorName) {
		return doctorServiceClient.searchDoctorsByName(requestId, doctorName);
	}

	@Retry(name = "patientSearchRead")
	public List<DoctorResponseDto> searchDoctorsByHospitalName(String requestId, String hospitalName) {
		return doctorServiceClient.searchDoctorsByHospitalName(requestId, hospitalName);
	}

	@Retry(name = "patientSearchRead")
	public List<DoctorResponseDto> findDoctors(String specialization, String city, String hospitalName, int size) {
		return doctorServiceClient.findDoctors(specialization, city, hospitalName, size);
	}

	@Retry(name = "patientSearchRead")
	public List<HospitalResponseDto> searchHospitalsByName(String requestId, String hospitalName) {
		return doctorServiceClient.searchHospitalsByName(requestId, hospitalName);
	}

	@Retry(name = "patientSearchRead")
	public List<String> searchSpecializations(String requestId, String specialization) {
		return doctorServiceClient.searchSpecializations(requestId, specialization);
	}

	@Retry(name = "patientSearchRead")
	public List<String> searchCities(String requestId, String city) {
		return doctorServiceClient.searchCities(requestId, city);
	}

	@Retry(name = "patientSearchRead")
	public DoctorAvailabilityResponseDto findAvailabilityByDoctorId(String requestId, Long doctorId,
			String availableDate) {
		return availabilityServiceClient.findAvailabilityByDoctorId(requestId, doctorId, availableDate);
	}

	@Retry(name = "patientSearchRead")
	public Map<Long, DoctorAvailabilityResponseDto> findAvailableByDoctorIds(String requestId,
			AvailabilitySearchRequest request) {
		return availabilityServiceClient.findAvailableByDoctorIds(requestId, request);
	}
}
