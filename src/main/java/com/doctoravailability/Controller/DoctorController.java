package com.doctoravailability.Controller;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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

import com.doctoravailability.dto.DoctorRequestDto;
import com.doctoravailability.dto.DoctorResponseDto;
import com.doctoravailability.dto.PagedResponseDto;
import com.doctoravailability.mapper.ApiMapper;
import com.doctoravailability.model.Doctor;
import com.doctoravailability.service.DoctorPhotoService;
import com.doctoravailability.service.DoctorService;
import com.doctoravailability.util.PaginationUtils;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/doctor")
public class DoctorController {

	@Autowired
	private DoctorService doctorservice;

	@Autowired
	private DoctorPhotoService doctorPhotoService;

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
		Page<Doctor> doctors = doctorservice.findAllDoctors(specilazation, city, hospitalName, pageable);
		return ResponseEntity.ok(PaginationUtils.toPagedResponse(doctors, ApiMapper::toDoctorResponse, sortBy, sortDir));
	}

	@PostMapping("/")
	public ResponseEntity<DoctorResponseDto> addTheDoctor(@Valid @RequestBody DoctorRequestDto doctorRequestDto) {
		Doctor savedDoctor = doctorservice.addNewDoctor(doctorRequestDto);
		return ResponseEntity.ok(ApiMapper.toDoctorResponse(savedDoctor));
	}

	@GetMapping("/{id}")
	public ResponseEntity<DoctorResponseDto> findDoctorById(@PathVariable Long id) {
		Doctor doctor = doctorservice.findDoctorById(id);
		return ResponseEntity.ok(ApiMapper.toDoctorResponse(doctor));
	}

	@PutMapping("/{id}")
	public ResponseEntity<DoctorResponseDto> updateDoctor(@PathVariable Long id,
			@Valid @RequestBody DoctorRequestDto doctorRequestDto) {
		Doctor updatedDoctor = doctorservice.updateDoctor(id, doctorRequestDto);
		return ResponseEntity.ok(ApiMapper.toDoctorResponse(updatedDoctor));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> deleteDoctor(@PathVariable Long id) {
		doctorservice.deleteDoctor(id);
		return ResponseEntity.ok("Doctor deleted successfully");
	}

	@PostMapping(path = "/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<DoctorResponseDto> uploadDoctorPhoto(@PathVariable Long id,
			@RequestPart("photo") MultipartFile photo) {
		Doctor doctor = doctorPhotoService.uploadDoctorPhoto(id, photo);
		return ResponseEntity.ok(ApiMapper.toDoctorResponse(doctor));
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
