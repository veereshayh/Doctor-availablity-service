package com.doctoravailability.notification;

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

import com.doctoravailability.notification.dto.PagedResponseDto;
import com.doctoravailability.notification.dto.PatientSubscriptionRequestDto;
import com.doctoravailability.notification.dto.PatientSubscriptionResponseDto;
import com.doctoravailability.notification.model.PatientSubscription;
import com.doctoravailability.notification.service.PatientSubscriptionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/subscription")
public class PatientSubscriptionController {

	private final PatientSubscriptionService patientSubscriptionService;

	public PatientSubscriptionController(PatientSubscriptionService patientSubscriptionService) {
		this.patientSubscriptionService = patientSubscriptionService;
	}

	@GetMapping("/")
	@PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
	public ResponseEntity<PagedResponseDto<PatientSubscriptionResponseDto>> findSubscriptions(
			@RequestParam Long patientId,
			@RequestParam(required = false) Boolean active,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate requiredDate,
			@RequestParam(required = false) Long doctorId,
			@RequestParam(required = false) String doctorName,
			@RequestParam(required = false) String hospitalName,
			@RequestParam(required = false) String specilazation,
			@RequestParam(required = false) String city,
			@RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size,
			@RequestParam(defaultValue = "id") String sortBy,
			@RequestParam(defaultValue = "asc") String sortDir) {
		Pageable pageable = PaginationUtils.createPageable(page, size, sortBy, sortDir);
		Page<PatientSubscription> subscriptions = patientSubscriptionService.findSubscriptions(patientId, active,
				requiredDate, doctorId, doctorName, hospitalName, specilazation, city, pageable);
		return ResponseEntity.ok(PaginationUtils.toPagedResponse(subscriptions, NotificationApiMapper::toResponse,
				sortBy, sortDir));
	}

	@GetMapping("/patient/{patientId}")
	@PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
	public ResponseEntity<PagedResponseDto<PatientSubscriptionResponseDto>> findSubscriptionsByPatient(
			@PathVariable Long patientId,
			@RequestParam(required = false) Boolean active,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate requiredDate,
			@RequestParam(required = false) Long doctorId,
			@RequestParam(required = false) String doctorName,
			@RequestParam(required = false) String hospitalName,
			@RequestParam(required = false) String specilazation,
			@RequestParam(required = false) String city,
			@RequestParam(defaultValue = "0") Integer page,
			@RequestParam(defaultValue = "10") Integer size,
			@RequestParam(defaultValue = "id") String sortBy,
			@RequestParam(defaultValue = "asc") String sortDir) {
		Pageable pageable = PaginationUtils.createPageable(page, size, sortBy, sortDir);
		Page<PatientSubscription> subscriptions = patientSubscriptionService.findSubscriptions(patientId, active,
				requiredDate, doctorId, doctorName, hospitalName, specilazation, city, pageable);
		return ResponseEntity.ok(PaginationUtils.toPagedResponse(subscriptions, NotificationApiMapper::toResponse,
				sortBy, sortDir));
	}

	@PostMapping("/")
	@PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
	public ResponseEntity<PatientSubscriptionResponseDto> addSubscription(
			@Valid @RequestBody PatientSubscriptionRequestDto request) {
		return ResponseEntity.ok(NotificationApiMapper.toResponse(patientSubscriptionService.addSubscription(request)));
	}

	@GetMapping("/{id}")
	@PostAuthorize("hasAnyRole('PATIENT','ADMIN') or returnObject.body == null")
	public ResponseEntity<PatientSubscriptionResponseDto> findSubscriptionById(@PathVariable Long id) {
		return ResponseEntity.ok(NotificationApiMapper.toResponse(patientSubscriptionService.findSubscriptionById(id)));
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
	public ResponseEntity<PatientSubscriptionResponseDto> updateSubscription(@PathVariable Long id,
			@Valid @RequestBody PatientSubscriptionRequestDto request) {
		return ResponseEntity.ok(NotificationApiMapper.toResponse(patientSubscriptionService.updateSubscription(id,
				request)));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasAnyRole('PATIENT','ADMIN')")
	public ResponseEntity<String> deleteSubscription(@PathVariable Long id) {
		patientSubscriptionService.deleteSubscription(id);
		return ResponseEntity.ok("Subscription deleted successfully");
	}
}
