package com.doctoravailability.repo;

import java.util.List;
import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.doctoravailability.model.NotificationLog;

@Repository
public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {

	NotificationLog findNotificationLogById(Long id);

	List<NotificationLog> findByPatientId(Long patientId);

	Page<NotificationLog> findByPatientId(Long patientId, Pageable pageable);

	Page<NotificationLog> findByPatientIdAndReadAtIsNull(Long patientId, Pageable pageable);

	Page<NotificationLog> findByPatientIdAndNotificationTypeIgnoreCase(Long patientId, String notificationType,
			Pageable pageable);

	Page<NotificationLog> findByPatientIdAndNotificationStatusIgnoreCase(Long patientId, String notificationStatus,
			Pageable pageable);

	Page<NotificationLog> findByPatientIdAndSentAtBetween(Long patientId, LocalDateTime fromDateTime,
			LocalDateTime toDateTime, Pageable pageable);

	Page<NotificationLog> findByPatientIdAndNotificationTypeIgnoreCaseAndNotificationStatusIgnoreCase(Long patientId,
			String notificationType, String notificationStatus, Pageable pageable);

	long countByNotificationStatusIgnoreCase(String notificationStatus);

	long countBySentAtBetween(LocalDateTime fromDateTime, LocalDateTime toDateTime);
}
