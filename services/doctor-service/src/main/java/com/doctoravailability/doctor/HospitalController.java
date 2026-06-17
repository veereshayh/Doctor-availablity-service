package com.doctoravailability.doctor;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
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

import com.doctoravailability.doctor.dto.HospitalRequestDto;
import com.doctoravailability.doctor.dto.HospitalResponseDto;
import com.doctoravailability.doctor.dto.PagedResponseDto;
import com.doctoravailability.doctor.model.Hospital;
import com.doctoravailability.doctor.service.HospitalService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/hospital")
public class HospitalController {

	private final HospitalService hospitalService;

	public HospitalController(HospitalService hospitalService) {
		this.hospitalService = hospitalService;
	}

	@GetMapping("/")
	public ResponseEntity<PagedResponseDto<HospitalResponseDto>> findAllHospital(
			@RequestParam(required = false) String city,
			@RequestParam(required = false) String hospitalName,
			@RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size,
			@RequestParam(defaultValue = "id") String sortBy,
			@RequestParam(defaultValue = "asc") String sortDir) {
		Pageable pageable = PaginationUtils.createPageable(page, size, sortBy, sortDir);
		Page<Hospital> hospitals = hospitalService.findAllHospitals(city, hospitalName, pageable);
		return ResponseEntity.ok(PaginationUtils.toPagedResponse(hospitals, ApiMapper::toHospitalResponse, sortBy, sortDir));
	}

	@PostMapping("/")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<HospitalResponseDto> addTheHospital(@Valid @RequestBody HospitalRequestDto hospitalRequestDto) {
		return ResponseEntity.ok(ApiMapper.toHospitalResponse(hospitalService.addNewHospital(hospitalRequestDto)));
	}

	@GetMapping("/{id}")
	public ResponseEntity<HospitalResponseDto> findHospitalById(@PathVariable Long id) {
		return ResponseEntity.ok(ApiMapper.toHospitalResponse(hospitalService.findHospitalById(id)));
	}

	@GetMapping("/search-by-name")
	public ResponseEntity<List<HospitalResponseDto>> searchHospitalsByName(@RequestParam String hospitalName) {
		return ResponseEntity.ok(
				hospitalService.searchHospitalsByName(hospitalName).stream().map(ApiMapper::toHospitalResponse).toList());
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<HospitalResponseDto> updateHospital(@PathVariable Long id,
			@Valid @RequestBody HospitalRequestDto hospitalRequestDto) {
		return ResponseEntity.ok(ApiMapper.toHospitalResponse(hospitalService.updateHospital(id, hospitalRequestDto)));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<String> deleteHospital(@PathVariable Long id) {
		hospitalService.deleteHospital(id);
		return ResponseEntity.ok("Hospital deleted successfully");
	}
}
