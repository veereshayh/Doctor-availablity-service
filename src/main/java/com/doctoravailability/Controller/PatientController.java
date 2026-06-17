package com.doctoravailability.Controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.doctoravailability.dto.PatientRequestDto;
import com.doctoravailability.dto.PatientResponseDto;
import com.doctoravailability.dto.PagedResponseDto;
import com.doctoravailability.mapper.ApiMapper;
import com.doctoravailability.model.Patient;
import com.doctoravailability.service.PatientService;
import com.doctoravailability.util.PaginationUtils;

@RestController
@RequestMapping("/patient")
public class PatientController {

	@Autowired
	private PatientService patientService;

	@GetMapping("/")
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
		Patient savedPatient = patientService.addNewPatient(patientRequestDto);
		return ResponseEntity.ok(ApiMapper.toPatientResponse(savedPatient));
	}

	@GetMapping("/{id}")
	public ResponseEntity<PatientResponseDto> findPatientById(@PathVariable Long id) {
		Patient patient = patientService.findPatientById(id);
		return ResponseEntity.ok(ApiMapper.toPatientResponse(patient));
	}

	@PutMapping("/{id}")
	public ResponseEntity<PatientResponseDto> updatePatient(@PathVariable Long id, @Valid @RequestBody PatientRequestDto patientRequestDto) {
		Patient updatedPatient = patientService.updatePatient(id, patientRequestDto);
		return ResponseEntity.ok(ApiMapper.toPatientResponse(updatedPatient));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> deletePatient(@PathVariable Long id) {
		patientService.deletePatient(id);
		return ResponseEntity.ok("Patient deleted successfully");
	}
}
