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

import com.doctoravailability.dto.PagedResponseDto;
import com.doctoravailability.dto.PatientSubscriptionRequestDto;
import com.doctoravailability.dto.PatientSubscriptionResponseDto;
import com.doctoravailability.mapper.ApiMapper;
import com.doctoravailability.model.PatientSubscription;
import com.doctoravailability.service.PatientSubscriptionService;
import com.doctoravailability.util.PaginationUtils;

@RestController
@RequestMapping("/subscription")
public class PatientSubscriptionController {

	@Autowired
	private PatientSubscriptionService patientSubscriptionService;

	@GetMapping("/")
	public ResponseEntity<PagedResponseDto<PatientSubscriptionResponseDto>> findAllSubscriptions(
			@RequestParam(required = false) Boolean active,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate requiredDate,
			@RequestParam(required = false) Long doctorId,
			@RequestParam(required = false) String hospitalName,
			@RequestParam(required = false) String specilazation,
			@RequestParam(required = false) String city,
			@RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size,
			@RequestParam(defaultValue = "id") String sortBy,
			@RequestParam(defaultValue = "asc") String sortDir) {
		Pageable pageable = PaginationUtils.createPageable(page, size, sortBy, sortDir);
		Page<PatientSubscription> subscriptions = patientSubscriptionService.findAllSubscriptions(active, requiredDate,
				doctorId, hospitalName, specilazation, city, pageable);
		return ResponseEntity.ok(
				PaginationUtils.toPagedResponse(subscriptions, ApiMapper::toPatientSubscriptionResponse, sortBy, sortDir));
	}

	@PostMapping("/")
	public ResponseEntity<PatientSubscriptionResponseDto> addSubscription(@Valid @RequestBody PatientSubscriptionRequestDto patientSubscriptionRequestDto) {
		return ResponseEntity.ok(ApiMapper
				.toPatientSubscriptionResponse(patientSubscriptionService.addSubscription(patientSubscriptionRequestDto)));
	}

	@GetMapping("/{id}")
	public ResponseEntity<PatientSubscriptionResponseDto> findSubscriptionById(@PathVariable Long id) {
		return ResponseEntity.ok(ApiMapper.toPatientSubscriptionResponse(patientSubscriptionService.findSubscriptionById(id)));
	}

	@GetMapping("/patient/{patientId}")
	public ResponseEntity<PagedResponseDto<PatientSubscriptionResponseDto>> findSubscriptionsByPatientId(
			@PathVariable Long patientId,
			@RequestParam(required = false) Boolean active,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate requiredDate,
			@RequestParam(required = false) Long doctorId,
			@RequestParam(required = false) String hospitalName,
			@RequestParam(required = false) String specilazation,
			@RequestParam(required = false) String city,
			@RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size,
			@RequestParam(defaultValue = "id") String sortBy,
			@RequestParam(defaultValue = "asc") String sortDir) {
		Pageable pageable = PaginationUtils.createPageable(page, size, sortBy, sortDir);
		Page<PatientSubscription> subscriptions = patientSubscriptionService.findSubscriptionsByPatientId(patientId,
				active, requiredDate, doctorId, hospitalName, specilazation, city, pageable);
		return ResponseEntity.ok(
				PaginationUtils.toPagedResponse(subscriptions, ApiMapper::toPatientSubscriptionResponse, sortBy, sortDir));
	}

	@PutMapping("/{id}")
	public ResponseEntity<PatientSubscriptionResponseDto> updateSubscription(@PathVariable Long id,
			@Valid @RequestBody PatientSubscriptionRequestDto patientSubscriptionRequestDto) {
		return ResponseEntity.ok(ApiMapper
				.toPatientSubscriptionResponse(patientSubscriptionService.updateSubscription(id, patientSubscriptionRequestDto)));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> deleteSubscription(@PathVariable Long id) {
		patientSubscriptionService.deleteSubscription(id);
		return ResponseEntity.ok("Subscription deleted successfully");
	}
}
