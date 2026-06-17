package com.doctoravailability.notification;

import java.time.LocalDate;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.doctoravailability.notification.dto.AdminNotificationStatsDto;
import com.doctoravailability.notification.repo.NotificationLogRepository;
import com.doctoravailability.notification.repo.PatientSubscriptionRepository;

@RestController
@RequestMapping("/internal/admin/notifications")
@PreAuthorize("hasRole('ADMIN')")
public class AdminNotificationController {

	private final NotificationLogRepository notificationLogRepository;
	private final PatientSubscriptionRepository patientSubscriptionRepository;

	public AdminNotificationController(NotificationLogRepository notificationLogRepository,
			PatientSubscriptionRepository patientSubscriptionRepository) {
		this.notificationLogRepository = notificationLogRepository;
		this.patientSubscriptionRepository = patientSubscriptionRepository;
	}

	@GetMapping("/stats")
	public ResponseEntity<AdminNotificationStatsDto> getNotificationStats() {
		LocalDate today = LocalDate.now();
		return ResponseEntity.ok(new AdminNotificationStatsDto(today, notificationLogRepository.count(),
				notificationLogRepository.countByNotificationStatusIgnoreCase("SENT"),
				notificationLogRepository.countByReadAtIsNull(),
				notificationLogRepository.countBySentAtBetween(today.atStartOfDay(), today.plusDays(1).atStartOfDay()),
				patientSubscriptionRepository.count(), patientSubscriptionRepository.countByActiveTrue()));
	}
}
