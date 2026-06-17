package com.doctoravailability.service;


import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.doctoravailability.dto.NotificationRequest;
import com.doctoravailability.dto.NotificationResponse;
import com.doctoravailability.model.DoctorAvailability;
import com.doctoravailability.model.NotificationLog;

public interface NotificationService {

	NotificationResponse sendAvailabilityNotification(NotificationRequest notificationRequest);

	void sendAutomaticNotificationsForAvailability(DoctorAvailability doctorAvailability);

	Page<NotificationLog> findAllNotifications(String notificationType, String notificationStatus, LocalDate fromDate,
			LocalDate toDate, Pageable pageable);

	Page<NotificationLog> findNotificationsByPatientId(Long patientId, String notificationType,
			String notificationStatus, LocalDate fromDate, LocalDate toDate, Pageable pageable);

	NotificationLog markNotificationAsRead(Long id);
}
