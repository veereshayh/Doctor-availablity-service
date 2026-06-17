package com.doctoravailability.Controller;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.doctoravailability.dto.DoctorResponseDto;
import com.doctoravailability.dto.HospitalResponseDto;
import com.doctoravailability.dto.PatientSearchResponse;
import com.doctoravailability.service.PatientSearchService;

@RestController
@RequestMapping("/patient")
public class PatientSearchController {

	@Autowired
	private PatientSearchService patientSearchService;

	@GetMapping("/search")
	public ResponseEntity<PatientSearchResponse> searchDoctorAvailability(
			@RequestParam(required = false) Long doctorId,
			@RequestParam(required = false) String hospitalName,
			@RequestParam(required = false) String specilazation,
			@RequestParam(required = false) String city,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate availableDate) {
		PatientSearchResponse response = patientSearchService.searchDoctorAvailability(doctorId, hospitalName,
				specilazation, city, availableDate);
		return ResponseEntity.ok(response);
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
	public ResponseEntity<Resource> loadDoctorPhoto(@PathVariable Long doctorId) throws IOException {
		Resource resource = patientSearchService.loadDoctorPhoto(doctorId);
		String fileName = patientSearchService.getDoctorPhotoFileName(doctorId);
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION,
						"inline; filename=\"" + (fileName != null ? fileName : "doctor-photo") + "\"")
				.contentType(resolveMediaType(fileName))
				.body(resource);
	}

	private MediaType resolveMediaType(String fileName) {
		if (fileName == null) {
			return MediaType.APPLICATION_OCTET_STREAM;
		}
		String lowerName = fileName.toLowerCase();
		if (lowerName.endsWith(".png")) {
			return MediaType.IMAGE_PNG;
		}
		if (lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg")) {
			return MediaType.IMAGE_JPEG;
		}
		return MediaType.APPLICATION_OCTET_STREAM;
	}
}
