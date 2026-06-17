package com.doctoravailability.admin.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import com.doctoravailability.admin.dto.AdminUserDto;
import com.doctoravailability.admin.dto.AdminUserPageDto;
import com.doctoravailability.admin.dto.AdminUserStatsDto;
import com.doctoravailability.admin.dto.DoctorVerificationDecisionRequest;
import com.doctoravailability.admin.dto.DoctorVerificationReviewDto;
import com.doctoravailability.admin.dto.UserEnabledRequest;

import java.util.List;

@FeignClient(name = "auth-service")
public interface AuthAdminClient {

	@GetMapping("/internal/admin/users")
	AdminUserPageDto findUsers(@RequestParam(required = false) String role, @RequestParam int page,
			@RequestParam int size);

	@GetMapping("/internal/admin/users/stats")
	AdminUserStatsDto getUserStats();

	@PatchMapping("/internal/admin/users/{id}/enabled")
	AdminUserDto updateUserEnabled(@PathVariable Long id, @RequestBody UserEnabledRequest request);

	@GetMapping("/internal/admin/doctors/pending-verification")
	List<DoctorVerificationReviewDto> findPendingDoctorVerifications();

	@GetMapping("/internal/admin/doctors/verification")
	List<DoctorVerificationReviewDto> findDoctorVerifications(@RequestParam(required = false) String status);

	@PostMapping("/internal/admin/doctors/{authUserId}/approve")
	DoctorVerificationReviewDto approveDoctor(@PathVariable Long authUserId,
			@RequestBody(required = false) DoctorVerificationDecisionRequest request);

	@PostMapping("/internal/admin/doctors/{authUserId}/reject")
	DoctorVerificationReviewDto rejectDoctor(@PathVariable Long authUserId,
			@RequestBody(required = false) DoctorVerificationDecisionRequest request);

	@GetMapping("/internal/admin/doctors/{authUserId}/certificate")
	ResponseEntity<byte[]> downloadDoctorCertificate(@PathVariable Long authUserId);
}
