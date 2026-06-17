package com.doctoravailability.patient;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.doctoravailability.patient.client.DoctorServiceDtos.DoctorResponseDto;
import com.doctoravailability.patient.client.DoctorServiceDtos.HospitalResponseDto;
import com.doctoravailability.patient.dto.PatientSearchResponse;
import com.doctoravailability.patient.service.PatientSearchService;

@RestController
@RequestMapping("/patient")
public class PatientSearchController {

	private final PatientSearchService patientSearchService;

	public PatientSearchController(PatientSearchService patientSearchService) {
		this.patientSearchService = patientSearchService;
	}

	@GetMapping("/search")
	@PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
	public ResponseEntity<PatientSearchResponse> searchDoctorAvailability(
			@RequestParam(required = false) Long doctorId,
			@RequestParam(required = false) String hospitalName,
			@RequestParam(required = false) String specilazation,
			@RequestParam(required = false) String city,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate availableDate) {
		return ResponseEntity.ok(
				patientSearchService.searchDoctorAvailability(doctorId, hospitalName, specilazation, city, availableDate));
	}

	@GetMapping("/doctors/search-by-name")
	public ResponseEntity<List<DoctorResponseDto>> searchDoctorsByName(@RequestParam String doctorName) {
		return ResponseEntity.ok(patientSearchService.searchDoctorsByName(doctorName));
	}

	@GetMapping("/doctors/search-by-hospital")
	public ResponseEntity<List<DoctorResponseDto>> searchDoctorsByHospitalName(@RequestParam String hospitalName) {
		return ResponseEntity.ok(patientSearchService.searchDoctorsByHospitalName(hospitalName));
	}

	@GetMapping("/hospitals/search-by-name")
	public ResponseEntity<List<HospitalResponseDto>> searchHospitalsByName(@RequestParam String hospitalName) {
		return ResponseEntity.ok(patientSearchService.searchHospitalsByName(hospitalName));
	}

	@GetMapping("/specializations/search")
	public ResponseEntity<List<String>> searchSpecializations(@RequestParam String specialization) {
		return ResponseEntity.ok(patientSearchService.searchSpecializations(specialization));
	}

	@GetMapping("/cities/search")
	public ResponseEntity<List<String>> searchCities(@RequestParam String city) {
		return ResponseEntity.ok(patientSearchService.searchCities(city));
	}

	@GetMapping("/doctors/{doctorId}/photo")
	public ResponseEntity<byte[]> loadDoctorPhoto(@PathVariable Long doctorId) {
		ResponseEntity<byte[]> response = patientSearchService.loadDoctorPhoto(doctorId);
		MediaType mediaType = response.getHeaders().getContentType() != null ? response.getHeaders().getContentType()
				: MediaType.APPLICATION_OCTET_STREAM;
		ResponseEntity.BodyBuilder builder = ResponseEntity.status(response.getStatusCode()).contentType(mediaType);
		String contentDisposition = response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION);
		if (contentDisposition != null) {
			builder.header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition);
		}
		return builder.body(response.getBody());
	}
}
