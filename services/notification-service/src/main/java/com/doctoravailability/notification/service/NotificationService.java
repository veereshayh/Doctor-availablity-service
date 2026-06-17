package com.doctoravailability.notification.service;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.doctoravailability.notification.dto.AvailabilityPublishedEvent;
import com.doctoravailability.notification.dto.PublishNotificationResponse;
import com.doctoravailability.notification.model.NotificationLog;

public interface NotificationService {

	PublishNotificationResponse publishAvailabilityUpdate(AvailabilityPublishedEvent event);

	Page<NotificationLog> findNotificationsByPatient(Long patientId, String notificationType, String notificationStatus,
			LocalDate fromDate, LocalDate toDate, Boolean unread, Pageable pageable);

	NotificationLog markNotificationAsRead(Long id);

	long countUnread(Long patientId);
}
