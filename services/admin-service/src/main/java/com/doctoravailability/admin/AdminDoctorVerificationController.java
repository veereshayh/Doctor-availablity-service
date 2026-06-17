package com.doctoravailability.admin;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.doctoravailability.admin.dto.DoctorVerificationDecisionRequest;
import com.doctoravailability.admin.dto.DoctorVerificationReviewDto;
import com.doctoravailability.admin.service.AdminOrchestrationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/admin/doctors")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDoctorVerificationController {

	private final AdminOrchestrationService adminService;

	public AdminDoctorVerificationController(AdminOrchestrationService adminService) {
		this.adminService = adminService;
	}

	@GetMapping("/pending-verification")
	public ResponseEntity<List<DoctorVerificationReviewDto>> findPendingDoctorVerifications() {
		return ResponseEntity.ok(adminService.findPendingDoctorVerifications());
	}

	@GetMapping("/verification")
	public ResponseEntity<List<DoctorVerificationReviewDto>> findDoctorVerifications(
			@RequestParam(required = false) String status) {
		return ResponseEntity.ok(adminService.findDoctorVerifications(status));
	}

	@PostMapping("/{authUserId}/approve")
	public ResponseEntity<DoctorVerificationReviewDto> approveDoctor(@PathVariable Long authUserId,
			@Valid @RequestBody(required = false) DoctorVerificationDecisionRequest request) {
		return ResponseEntity.ok(adminService.approveDoctor(authUserId, request));
	}

	@PostMapping("/{authUserId}/reject")
	public ResponseEntity<DoctorVerificationReviewDto> rejectDoctor(@PathVariable Long authUserId,
			@Valid @RequestBody(required = false) DoctorVerificationDecisionRequest request) {
		return ResponseEntity.ok(adminService.rejectDoctor(authUserId, request));
	}

	@GetMapping("/{authUserId}/certificate")
	public ResponseEntity<byte[]> downloadDoctorCertificate(@PathVariable Long authUserId) {
		return adminService.downloadDoctorCertificate(authUserId);
	}
}
