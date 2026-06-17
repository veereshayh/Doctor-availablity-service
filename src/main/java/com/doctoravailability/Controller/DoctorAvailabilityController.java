package com.doctoravailability.Controller;

import java.util.List;
import java.time.LocalDate;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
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

import com.doctoravailability.dto.DoctorAvailabilityRequestDto;
import com.doctoravailability.dto.DoctorAvailabilityResponseDto;
import com.doctoravailability.dto.PagedResponseDto;
import com.doctoravailability.mapper.ApiMapper;
import com.doctoravailability.model.DoctorAvailability;
import com.doctoravailability.service.DoctorAvailabilityService;
import com.doctoravailability.util.PaginationUtils;

@RestController
@RequestMapping("/doctoravailability")
public class DoctorAvailabilityController {

	@Autowired
	private DoctorAvailabilityService doctorAvailabilityService;

	@GetMapping("/")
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
		return ResponseEntity.ok(
				PaginationUtils.toPagedResponse(availabilityPage, ApiMapper::toDoctorAvailabilityResponse, sortBy, sortDir));
	}

	@PostMapping("/")
	public ResponseEntity<DoctorAvailabilityResponseDto> addDoctorAvailability(@Valid @RequestBody DoctorAvailabilityRequestDto doctorAvailabilityRequestDto) {
		DoctorAvailability savedAvailability = doctorAvailabilityService.addDoctorAvailability(doctorAvailabilityRequestDto);
		return ResponseEntity.ok(ApiMapper.toDoctorAvailabilityResponse(savedAvailability));
	}

	@GetMapping("/{id}")
	public ResponseEntity<DoctorAvailabilityResponseDto> findDoctorAvailabilityById(@PathVariable Long id) {
		DoctorAvailability doctorAvailability = doctorAvailabilityService.findDoctorAvailabilityById(id);
		return ResponseEntity.ok(ApiMapper.toDoctorAvailabilityResponse(doctorAvailability));
	}

	@GetMapping("/doctor/{doctorId}")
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
		return ResponseEntity.ok(
				PaginationUtils.toPagedResponse(availabilityPage, ApiMapper::toDoctorAvailabilityResponse, sortBy, sortDir));
	}

	@PutMapping("/{id}")
	public ResponseEntity<DoctorAvailabilityResponseDto> updateDoctorAvailability(@PathVariable Long id,
			@Valid @RequestBody DoctorAvailabilityRequestDto doctorAvailabilityRequestDto) {
		DoctorAvailability updatedAvailability = doctorAvailabilityService.updateDoctorAvailability(id,
				doctorAvailabilityRequestDto);
		return ResponseEntity.ok(ApiMapper.toDoctorAvailabilityResponse(updatedAvailability));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> deleteDoctorAvailability(@PathVariable Long id) {
		doctorAvailabilityService.deleteDoctorAvailability(id);
		return ResponseEntity.ok("Doctor availability deleted successfully");
	}
}
