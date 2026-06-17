package com.doctoravailability.admin.client;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.doctoravailability.admin.dto.AdminAvailabilityStatsDto;
import com.doctoravailability.admin.dto.AdminNotificationStatsDto;
import com.doctoravailability.admin.dto.AdminUserPageDto;
import com.doctoravailability.admin.dto.AdminUserStatsDto;
import com.doctoravailability.admin.dto.DoctorResponseDto;
import com.doctoravailability.admin.dto.DoctorVerificationReviewDto;

import io.github.resilience4j.retry.annotation.Retry;

/**
 * Retries only read operations used by the admin dashboard and verification
 * review screens. Administrative state-changing calls bypass this adapter.
 */
@Component
public class ResilientAdminReadClient {

	private final AuthAdminClient authAdminClient;
	private final DoctorAdminClient doctorAdminClient;
	private final AvailabilityAdminClient availabilityAdminClient;
	private final NotificationAdminClient notificationAdminClient;

	public ResilientAdminReadClient(AuthAdminClient authAdminClient, DoctorAdminClient doctorAdminClient,
			AvailabilityAdminClient availabilityAdminClient, NotificationAdminClient notificationAdminClient) {
		this.authAdminClient = authAdminClient;
		this.doctorAdminClient = doctorAdminClient;
		this.availabilityAdminClient = availabilityAdminClient;
		this.notificationAdminClient = notificationAdminClient;
	}

	@Retry(name = "adminRead")
	public AdminUserPageDto findUsers(String role, int page, int size) {
		return authAdminClient.findUsers(role, page, size);
	}

	@Retry(name = "adminRead")
	public AdminUserStatsDto getUserStats() {
		return authAdminClient.getUserStats();
	}

	@Retry(name = "adminRead")
	public List<DoctorVerificationReviewDto> findPendingDoctorVerifications() {
		return authAdminClient.findPendingDoctorVerifications();
	}

	@Retry(name = "adminRead")
	public List<DoctorVerificationReviewDto> findDoctorVerifications(String status) {
		return authAdminClient.findDoctorVerifications(status);
	}

	@Retry(name = "adminRead")
	public ResponseEntity<byte[]> downloadDoctorCertificate(Long authUserId) {
		return authAdminClient.downloadDoctorCertificate(authUserId);
	}

	@Retry(name = "adminRead")
	public DoctorResponseDto findDoctorById(Long doctorId) {
		return doctorAdminClient.findDoctorById(doctorId);
	}

	@Retry(name = "adminRead")
	public AdminAvailabilityStatsDto getAvailabilityStats() {
		return availabilityAdminClient.getAvailabilityStats();
	}

	@Retry(name = "adminRead")
	public AdminNotificationStatsDto getNotificationStats() {
		return notificationAdminClient.getNotificationStats();
	}
}
