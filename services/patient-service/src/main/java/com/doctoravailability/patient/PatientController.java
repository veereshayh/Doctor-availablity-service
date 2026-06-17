package com.doctoravailability.patient;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
import org.springframework.web.bind.annotation.RestController;

import com.doctoravailability.patient.dto.PagedResponseDto;
import com.doctoravailability.patient.dto.PatientRequestDto;
import com.doctoravailability.patient.dto.PatientResponseDto;
import com.doctoravailability.patient.model.Patient;
import com.doctoravailability.patient.service.PatientService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/patient")
public class PatientController {

	private final PatientService patientService;

	public PatientController(PatientService patientService) {
		this.patientService = patientService;
	}

	@GetMapping("/")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<PagedResponseDto<PatientResponseDto>> findAllPatients(
			@RequestParam(required = false) String city,
			@RequestParam(required = false) String preferredNotificationType,
			@RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size,
			@RequestParam(defaultValue = "id") String sortBy,
			@RequestParam(defaultValue = "asc") String sortDir) {
		Pageable pageable = PaginationUtils.createPageable(page, size, sortBy, sortDir);
		Page<Patient> patients = patientService.findAllPatients(city, preferredNotificationType, pageable);
		return ResponseEntity.ok(PaginationUtils.toPagedResponse(patients, ApiMapper::toPatientResponse, sortBy, sortDir));
	}

	@PostMapping("/")
	public ResponseEntity<PatientResponseDto> addPatient(@Valid @RequestBody PatientRequestDto patientRequestDto) {
		return ResponseEntity.ok(ApiMapper.toPatientResponse(patientService.addNewPatient(patientRequestDto)));
	}

	@GetMapping("/{id}")
	@PostAuthorize("hasAnyRole('PATIENT','DOCTOR','ADMIN') or returnObject.body == null")
	public ResponseEntity<PatientResponseDto> findPatientById(@PathVariable Long id) {
		return ResponseEntity.ok(ApiMapper.toPatientResponse(patientService.findPatientById(id)));
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
	public ResponseEntity<PatientResponseDto> updatePatient(@PathVariable Long id,
			@Valid @RequestBody PatientRequestDto patientRequestDto) {
		return ResponseEntity.ok(ApiMapper.toPatientResponse(patientService.updatePatient(id, patientRequestDto)));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<String> deletePatient(@PathVariable Long id) {
		patientService.deletePatient(id);
		return ResponseEntity.ok("Patient deleted successfully");
	}
}
