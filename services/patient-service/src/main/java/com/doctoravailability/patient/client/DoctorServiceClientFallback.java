package com.doctoravailability.patient.client;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.patient.client.DoctorServiceDtos.DoctorResponseDto;
import com.doctoravailability.patient.client.DoctorServiceDtos.HospitalResponseDto;
import com.doctoravailability.patient.client.DoctorServiceDtos.PagedResponseDto;

@Component
public class DoctorServiceClientFallback implements DoctorServiceClient {

	@Override
	public DoctorResponseDto findDoctorById(String requestId, Long doctorId) {
		throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
				"doctor-service is temporarily unavailable. Please try searching again shortly.");
	}

	@Override
	public List<DoctorResponseDto> searchDoctorsByName(String requestId, String doctorName) {
		throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
				"doctor-service is temporarily unavailable. Doctor suggestions cannot be loaded right now.");
	}

	@Override
	public List<DoctorResponseDto> searchDoctorsByHospitalName(String requestId, String hospitalName) {
		throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
				"doctor-service is temporarily unavailable. Hospital doctor suggestions cannot be loaded right now.");
	}

	@Override
	public PagedResponseDto<DoctorResponseDto> findDoctorsPage(String requestId, String specilazation, String city,
			String hospitalName, Integer page, Integer size, String sortBy, String sortDir) {
		throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
				"doctor-service is temporarily unavailable. Doctor availability search cannot be completed right now.");
	}

	@Override
	public List<HospitalResponseDto> searchHospitalsByName(String requestId, String hospitalName) {
		throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
				"doctor-service is temporarily unavailable. Hospital suggestions cannot be loaded right now.");
	}

	@Override
	public List<String> searchSpecializations(String requestId, String specialization) {
		throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
				"doctor-service is temporarily unavailable. Specialization suggestions cannot be loaded right now.");
	}

	@Override
	public List<String> searchCities(String requestId, String city) {
		throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
				"doctor-service is temporarily unavailable. City suggestions cannot be loaded right now.");
	}
}
