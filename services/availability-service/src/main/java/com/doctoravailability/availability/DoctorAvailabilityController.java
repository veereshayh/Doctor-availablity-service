package com.doctoravailability.availability;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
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

import com.doctoravailability.availability.dto.DoctorAvailabilityRequestDto;
import com.doctoravailability.availability.dto.DoctorAvailabilityResponseDto;
import com.doctoravailability.availability.dto.PagedResponseDto;
import com.doctoravailability.availability.model.DoctorAvailability;
import com.doctoravailability.availability.service.DoctorAvailabilityService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/doctoravailability")
public class DoctorAvailabilityController {

	private final DoctorAvailabilityService doctorAvailabilityService;

	public DoctorAvailabilityController(DoctorAvailabilityService doctorAvailabilityService) {
		this.doctorAvailabilityService = doctorAvailabilityService;
	}

	@GetMapping("/")
	@PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
	public ResponseEntity<PagedResponseDto<DoctorAvailabilityResponseDto>> findAllDoctorAvailability(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate availableDate,
			@RequestParam(required = false) String availabilityStatus,
			@RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size,
			@RequestParam(defaultValue = "id") String sortBy,
			@RequestParam(defaultValue = "asc") String sortDir) {
		Pageable pageable = PaginationUtils.createPageable(page, size, sortBy, sortDir);
		Page<DoctorAvailability> availabilityPage = doctorAvailabilityService.findAllDoctorAvailability(availableDate,
				availabilityStatus, pageable);
		return ResponseEntity.ok(PaginationUtils.toPagedResponse(availabilityPage, AvailabilityApiMapper::toResponse, sortBy,
				sortDir));
	}

	@PostMapping("/")
	@PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
	public ResponseEntity<DoctorAvailabilityResponseDto> addDoctorAvailability(
			@Valid @RequestBody DoctorAvailabilityRequestDto doctorAvailabilityRequestDto) {
		return ResponseEntity.ok(
				AvailabilityApiMapper.toResponse(doctorAvailabilityService.addDoctorAvailability(doctorAvailabilityRequestDto)));
	}

	@GetMapping("/{id}")
	@PostAuthorize("hasAnyRole('PATIENT','DOCTOR','ADMIN') or returnObject.body == null")
	public ResponseEntity<DoctorAvailabilityResponseDto> findDoctorAvailabilityById(@PathVariable Long id) {
		return ResponseEntity.ok(AvailabilityApiMapper.toResponse(doctorAvailabilityService.findDoctorAvailabilityById(id)));
	}

	@GetMapping("/doctor/{doctorId}")
	@PreAuthorize("hasAnyRole('PATIENT','DOCTOR','ADMIN')")
	public ResponseEntity<PagedResponseDto<DoctorAvailabilityResponseDto>> findDoctorAvailabilityByDoctorId(
			@PathVariable Long doctorId,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate availableDate,
			@RequestParam(required = false) String availabilityStatus,
			@RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size,
			@RequestParam(defaultValue = "id") String sortBy,
			@RequestParam(defaultValue = "asc") String sortDir) {
		Pageable pageable = PaginationUtils.createPageable(page, size, sortBy, sortDir);
		Page<DoctorAvailability> availabilityPage = doctorAvailabilityService.findDoctorAvailabilityByDoctorId(doctorId,
				availableDate, availabilityStatus, pageable);
		return ResponseEntity.ok(PaginationUtils.toPagedResponse(availabilityPage, AvailabilityApiMapper::toResponse, sortBy,
				sortDir));
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
	public ResponseEntity<DoctorAvailabilityResponseDto> updateDoctorAvailability(@PathVariable Long id,
			@Valid @RequestBody DoctorAvailabilityRequestDto doctorAvailabilityRequestDto) {
		return ResponseEntity.ok(AvailabilityApiMapper
				.toResponse(doctorAvailabilityService.updateDoctorAvailability(id, doctorAvailabilityRequestDto)));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
	public ResponseEntity<String> deleteDoctorAvailability(@PathVariable Long id) {
		doctorAvailabilityService.deleteDoctorAvailability(id);
		return ResponseEntity.ok("Doctor availability deleted successfully");
	}
}
