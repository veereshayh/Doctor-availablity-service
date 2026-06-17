package com.doctoravailability.patient.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;

import com.doctoravailability.patient.client.DoctorServiceDtos.DoctorResponseDto;
import com.doctoravailability.patient.client.DoctorServiceDtos.HospitalResponseDto;
import com.doctoravailability.patient.dto.PatientSearchResponse;

public interface PatientSearchService {

	PatientSearchResponse searchDoctorAvailability(Long doctorId, String hospitalName, String specilazation, String city,
			LocalDate availableDate);

	List<DoctorResponseDto> searchDoctorsByName(String doctorName);

	List<DoctorResponseDto> searchDoctorsByHospitalName(String hospitalName);

	List<HospitalResponseDto> searchHospitalsByName(String hospitalName);

	List<String> searchSpecializations(String specialization);

	List<String> searchCities(String city);

	ResponseEntity<byte[]> loadDoctorPhoto(Long doctorId);
}
