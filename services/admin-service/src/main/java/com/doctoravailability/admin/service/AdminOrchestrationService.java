package com.doctoravailability.admin.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.admin.client.AuthAdminClient;
import com.doctoravailability.admin.client.DoctorAdminClient;
import com.doctoravailability.admin.client.ResilientAdminReadClient;
import com.doctoravailability.admin.dto.AdminAvailabilityStatsDto;
import com.doctoravailability.admin.dto.AdminDashboardStatsDto;
import com.doctoravailability.admin.dto.AdminNotificationStatsDto;
import com.doctoravailability.admin.dto.AdminUserDto;
import com.doctoravailability.admin.dto.AdminUserPageDto;
import com.doctoravailability.admin.dto.AdminUserStatsDto;
import com.doctoravailability.admin.dto.DoctorResponseDto;
import com.doctoravailability.admin.dto.DoctorVerificationDecisionRequest;
import com.doctoravailability.admin.dto.DoctorVerificationReviewDto;
import com.doctoravailability.admin.dto.DoctorVerificationUpdateRequest;
import com.doctoravailability.admin.dto.UserEnabledRequest;

import feign.FeignException;

@Service
public class AdminOrchestrationService {

	private final AuthAdminClient authAdminClient;
	private final DoctorAdminClient doctorAdminClient;
	private final ResilientAdminReadClient readClient;

	public AdminOrchestrationService(AuthAdminClient authAdminClient, DoctorAdminClient doctorAdminClient,
			ResilientAdminReadClient readClient) {
		this.authAdminClient = authAdminClient;
		this.doctorAdminClient = doctorAdminClient;
		this.readClient = readClient;
	}

	public AdminDashboardStatsDto getDashboardStats() {
		LocalDate today = LocalDate.now();
		AdminUserStatsDto stats = readClient.getUserStats();
		AdminAvailabilityStatsDto availabilityStats = safeAvailabilityStats(today);
		AdminNotificationStatsDto notificationStats = safeNotificationStats(today);
		return new AdminDashboardStatsDto(today, stats.totalUsers(), stats.doctorsCount(),
				stats.patientsCount(), stats.adminsCount(), stats.enabledUsers(), stats.disabledUsers(),
				stats.pendingDoctorVerifications(), stats.approvedDoctorVerifications(),
				stats.rejectedDoctorVerifications(), availabilityStats.totalAvailabilityEntries(),
				availabilityStats.todayAvailabilityEntries(), availabilityStats.todayAvailableEntries(),
				availabilityStats.todayUnavailableEntries(), availabilityStats.weeklyScheduleEntries(),
				notificationStats.totalNotifications(), notificationStats.sentNotifications(),
				notificationStats.unreadNotifications(), notificationStats.todayNotifications(),
				notificationStats.subscriptions(), notificationStats.activeSubscriptions());
	}

	public AdminUserPageDto findUsers(String role, int page, int size) {
		return readClient.findUsers(role, page, size);
	}

	public AdminUserDto updateUserEnabled(Long id, UserEnabledRequest request) {
		return authAdminClient.updateUserEnabled(id, request);
	}

	public List<DoctorVerificationReviewDto> findPendingDoctorVerifications() {
		return readClient.findPendingDoctorVerifications().stream().map(this::withDoctorDetails).toList();
	}

	public List<DoctorVerificationReviewDto> findDoctorVerifications(String status) {
		return readClient.findDoctorVerifications(status).stream().map(this::withDoctorDetails).toList();
	}

	public DoctorVerificationReviewDto approveDoctor(Long authUserId, DoctorVerificationDecisionRequest request) {
		DoctorVerificationReviewDto review = authAdminClient.approveDoctor(authUserId, request);
		syncDoctorVerification(review, "APPROVED");
		return withDoctorDetails(review);
	}

	public DoctorVerificationReviewDto rejectDoctor(Long authUserId, DoctorVerificationDecisionRequest request) {
		DoctorVerificationReviewDto review = authAdminClient.rejectDoctor(authUserId, request);
		syncDoctorVerification(review, "REJECTED");
		return withDoctorDetails(review);
	}

	public ResponseEntity<byte[]> downloadDoctorCertificate(Long authUserId) {
		return readClient.downloadDoctorCertificate(authUserId);
	}

	private AdminAvailabilityStatsDto safeAvailabilityStats(LocalDate today) {
		try {
			return readClient.getAvailabilityStats();
		} catch (FeignException exception) {
			return AdminAvailabilityStatsDto.empty(today);
		}
	}

	private AdminNotificationStatsDto safeNotificationStats(LocalDate today) {
		try {
			return readClient.getNotificationStats();
		} catch (FeignException exception) {
			return AdminNotificationStatsDto.empty(today);
		}
	}

	private DoctorVerificationReviewDto withDoctorDetails(DoctorVerificationReviewDto review) {
		if (review.doctorId() == null) {
			return review;
		}
		try {
			DoctorResponseDto doctor = readClient.findDoctorById(review.doctorId());
			return new DoctorVerificationReviewDto(review.authUserId(), review.doctorId(), review.username(),
					doctor.doctorName(), doctor.hospitalName(), doctor.city(), review.verificationStatus(),
					review.doctorVerified(), review.certificateFileName(), review.verificationNotes(),
					review.verifiedAt(), review.verifiedBy());
		} catch (FeignException.NotFound exception) {
			return review;
		}
	}

	private void syncDoctorVerification(DoctorVerificationReviewDto review, String status) {
		if (review.doctorId() == null) {
			return;
		}
		try {
			doctorAdminClient.updateVerification(review.doctorId(),
					new DoctorVerificationUpdateRequest(status, review.verificationNotes()));
		} catch (FeignException exception) {
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
					"Doctor account was updated, but doctor-service verification sync failed", exception);
		}
	}
}
