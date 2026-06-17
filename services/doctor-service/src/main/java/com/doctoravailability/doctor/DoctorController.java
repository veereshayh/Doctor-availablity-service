package com.doctoravailability.doctor;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.doctoravailability.doctor.dto.DoctorRequestDto;
import com.doctoravailability.doctor.dto.DoctorResponseDto;
import com.doctoravailability.doctor.dto.PagedResponseDto;
import com.doctoravailability.doctor.model.Doctor;
import com.doctoravailability.doctor.service.DoctorPhotoService;
import com.doctoravailability.doctor.service.DoctorService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/doctor")
public class DoctorController {

	private final DoctorService doctorService;
	private final DoctorPhotoService doctorPhotoService;

	public DoctorController(DoctorService doctorService, DoctorPhotoService doctorPhotoService) {
		this.doctorService = doctorService;
		this.doctorPhotoService = doctorPhotoService;
	}

	@GetMapping("/")
	public ResponseEntity<PagedResponseDto<DoctorResponseDto>> findAllDoctors(
			@RequestParam(required = false) String specilazation,
			@RequestParam(required = false) String city,
			@RequestParam(required = false) String hospitalName,
			@RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size,
			@RequestParam(defaultValue = "id") String sortBy,
			@RequestParam(defaultValue = "asc") String sortDir) {
		Pageable pageable = PaginationUtils.createPageable(page, size, sortBy, sortDir);
		Page<Doctor> doctors = doctorService.findAllDoctors(specilazation, city, hospitalName, pageable);
		return ResponseEntity.ok(PaginationUtils.toPagedResponse(doctors, ApiMapper::toDoctorResponse, sortBy, sortDir));
	}

	@PostMapping("/")
	public ResponseEntity<DoctorResponseDto> addTheDoctor(@Valid @RequestBody DoctorRequestDto doctorRequestDto) {
		return ResponseEntity.ok(ApiMapper.toDoctorResponse(doctorService.addNewDoctor(doctorRequestDto)));
	}

	@GetMapping("/{id}")
	@PostAuthorize("hasAnyRole('PATIENT','DOCTOR','ADMIN') or returnObject.body == null")
	public ResponseEntity<DoctorResponseDto> findDoctorById(@PathVariable Long id) {
		return ResponseEntity.ok(ApiMapper.toDoctorResponse(doctorService.findDoctorById(id)));
	}

	@GetMapping("/search-by-name")
	public ResponseEntity<List<DoctorResponseDto>> searchDoctorsByName(@RequestParam String doctorName) {
		return ResponseEntity.ok(doctorService.searchDoctorsByName(doctorName).stream().map(ApiMapper::toDoctorResponse)
				.toList());
	}

	@GetMapping("/search-by-hospital")
	public ResponseEntity<List<DoctorResponseDto>> searchDoctorsByHospitalName(@RequestParam String hospitalName) {
		return ResponseEntity.ok(
				doctorService.searchDoctorsByHospitalName(hospitalName).stream().map(ApiMapper::toDoctorResponse).toList());
	}

	@GetMapping("/specializations/search")
	public ResponseEntity<List<String>> searchSpecializations(@RequestParam String specialization) {
		return ResponseEntity.ok(doctorService.searchSpecializations(specialization));
	}

	@GetMapping("/cities/search")
	public ResponseEntity<List<String>> searchCities(@RequestParam String city) {
		return ResponseEntity.ok(doctorService.searchCities(city));
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
	public ResponseEntity<DoctorResponseDto> updateDoctor(@PathVariable Long id,
			@Valid @RequestBody DoctorRequestDto doctorRequestDto) {
		return ResponseEntity.ok(ApiMapper.toDoctorResponse(doctorService.updateDoctor(id, doctorRequestDto)));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<String> deleteDoctor(@PathVariable Long id) {
		doctorService.deleteDoctor(id);
		return ResponseEntity.ok("Doctor deleted successfully");
	}

	@PostMapping("/{id}/verification")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<DoctorResponseDto> updateVerification(@PathVariable Long id,
			@RequestBody Map<String, String> request) {
		return ResponseEntity.ok(ApiMapper.toDoctorResponse(
				doctorService.updateVerificationStatus(id, request.get("status"), request.get("notes"))));
	}

	@PostMapping(path = "/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
	public ResponseEntity<DoctorResponseDto> uploadDoctorPhoto(@PathVariable Long id,
			@RequestPart("photo") MultipartFile photo) {
		return ResponseEntity.ok(ApiMapper.toDoctorResponse(doctorPhotoService.uploadDoctorPhoto(id, photo)));
	}

	@GetMapping("/{id}/photo")
	public ResponseEntity<Resource> downloadDoctorPhoto(@PathVariable Long id) throws IOException {
		Resource resource = doctorPhotoService.loadDoctorPhoto(id);
		String fileName = doctorPhotoService.getDoctorPhotoFileName(id);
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
