package com.doctoravailability.availability;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.doctoravailability.availability.dto.AvailabilitySearchRequest;
import com.doctoravailability.availability.dto.DoctorAvailabilityResponseDto;
import com.doctoravailability.availability.service.DoctorAvailabilityLookupService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/availability")
public class DoctorAvailabilityLookupController {

	private final DoctorAvailabilityLookupService doctorAvailabilityLookupService;

	public DoctorAvailabilityLookupController(DoctorAvailabilityLookupService doctorAvailabilityLookupService) {
		this.doctorAvailabilityLookupService = doctorAvailabilityLookupService;
	}

	@GetMapping("/doctor/{doctorId}")
	@PreAuthorize("hasAnyRole('PATIENT','DOCTOR','ADMIN')")
	public ResponseEntity<DoctorAvailabilityResponseDto> findAvailabilityByDoctorId(@PathVariable Long doctorId,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate availableDate) {
		return ResponseEntity.ok(doctorAvailabilityLookupService.findAvailabilityByDoctorId(doctorId, availableDate));
	}

	@PostMapping("/search")
	@PreAuthorize("hasAnyRole('PATIENT','DOCTOR','ADMIN')")
	public ResponseEntity<Map<Long, DoctorAvailabilityResponseDto>> searchAvailability(
			@Valid @RequestBody AvailabilitySearchRequest request) {
		return ResponseEntity.ok(
				doctorAvailabilityLookupService.findAvailableByDoctorIds(List.copyOf(request.doctorIds()), request.availableDate()));
	}
}
