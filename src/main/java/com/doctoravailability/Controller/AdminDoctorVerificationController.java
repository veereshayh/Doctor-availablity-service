package com.doctoravailability.Controller;

import java.io.IOException;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.doctoravailability.dto.DoctorVerificationDecisionRequest;
import com.doctoravailability.dto.DoctorVerificationReviewDto;
import com.doctoravailability.service.DoctorVerificationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/admin/doctors")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDoctorVerificationController {

	private final DoctorVerificationService doctorVerificationService;

	public AdminDoctorVerificationController(DoctorVerificationService doctorVerificationService) {
		this.doctorVerificationService = doctorVerificationService;
	}

	@GetMapping("/pending-verification")
	public ResponseEntity<List<DoctorVerificationReviewDto>> findPendingDoctorVerifications() {
		return ResponseEntity.ok(doctorVerificationService.findPendingDoctorVerifications());
	}

	@PostMapping("/{authUserId}/approve")
	public ResponseEntity<DoctorVerificationReviewDto> approveDoctor(@PathVariable Long authUserId,
			@Valid @RequestBody(required = false) DoctorVerificationDecisionRequest request, Authentication authentication) {
		String notes = request != null ? request.getVerificationNotes() : null;
		return ResponseEntity.ok(
				doctorVerificationService.approveDoctor(authUserId, authentication.getName(), notes));
	}

	@PostMapping("/{authUserId}/reject")
	public ResponseEntity<DoctorVerificationReviewDto> rejectDoctor(@PathVariable Long authUserId,
			@Valid @RequestBody(required = false) DoctorVerificationDecisionRequest request, Authentication authentication) {
		String notes = request != null ? request.getVerificationNotes() : null;
		return ResponseEntity.ok(
				doctorVerificationService.rejectDoctor(authUserId, authentication.getName(), notes));
	}

	@GetMapping("/{authUserId}/certificate")
	public ResponseEntity<Resource> downloadDoctorCertificate(@PathVariable Long authUserId) throws IOException {
		Resource resource = doctorVerificationService.loadDoctorCertificate(authUserId);
		String fileName = doctorVerificationService.getCertificateFileName(authUserId);
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
				.contentType(resolveMediaType(fileName))
				.body(resource);
	}

	private MediaType resolveMediaType(String fileName) {
		if (fileName == null) {
			return MediaType.APPLICATION_OCTET_STREAM;
		}
		String lowerName = fileName.toLowerCase();
		if (lowerName.endsWith(".pdf")) {
			return MediaType.APPLICATION_PDF;
		}
		if (lowerName.endsWith(".png")) {
			return MediaType.IMAGE_PNG;
		}
		if (lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg")) {
			return MediaType.IMAGE_JPEG;
		}
		return MediaType.APPLICATION_OCTET_STREAM;
	}
}
