package com.doctoravailability.service;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.core.io.Resource;

import com.doctoravailability.dto.DoctorResponseDto;
import com.doctoravailability.dto.HospitalResponseDto;
import com.doctoravailability.dto.PatientSearchResponse;

public interface PatientSearchService {

	PatientSearchResponse searchDoctorAvailability(Long doctorId, String hospitalName, String specilazation, String city,
			LocalDate availableDate);

	List<DoctorResponseDto> searchDoctorsByName(String doctorName);

	List<DoctorResponseDto> searchDoctorsByHospitalName(String hospitalName);

	List<HospitalResponseDto> searchHospitalsByName(String hospitalName);

	List<String> searchSpecializations(String specialization);

	List<String> searchCities(String city);

	Resource loadDoctorPhoto(Long doctorId) throws IOException;

	String getDoctorPhotoFileName(Long doctorId);
}
