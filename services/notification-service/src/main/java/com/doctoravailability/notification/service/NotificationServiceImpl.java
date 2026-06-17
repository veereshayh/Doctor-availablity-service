package com.doctoravailability.notification.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.notification.dto.AvailabilityPublishedEvent;
import com.doctoravailability.notification.dto.PublishNotificationResponse;
import com.doctoravailability.notification.model.NotificationLog;
import com.doctoravailability.notification.model.PatientSubscription;
import com.doctoravailability.notification.repo.NotificationLogRepository;
import com.doctoravailability.notification.repo.PatientSubscriptionRepository;

@Service
public class NotificationServiceImpl implements NotificationService {

	private static final Logger log = LoggerFactory.getLogger(NotificationServiceImpl.class);
	private static final Duration PUBLISH_LOCK_TIMEOUT = Duration.ofSeconds(5);

	private final NotificationLogRepository notificationLogRepository;
	private final PatientSubscriptionRepository patientSubscriptionRepository;
	private final NotificationDeliveryService notificationDeliveryService;
	private final NotificationPublishLockManager notificationPublishLockManager;
	private final ExecutorService notificationExecutorService;

	public NotificationServiceImpl(NotificationLogRepository notificationLogRepository,
			PatientSubscriptionRepository patientSubscriptionRepository,
			NotificationDeliveryService notificationDeliveryService,
			NotificationPublishLockManager notificationPublishLockManager,
			ExecutorService notificationExecutorService) {
		this.notificationLogRepository = notificationLogRepository;
		this.patientSubscriptionRepository = patientSubscriptionRepository;
		this.notificationDeliveryService = notificationDeliveryService;
		this.notificationPublishLockManager = notificationPublishLockManager;
		this.notificationExecutorService = notificationExecutorService;
	}

	@Override
	public PublishNotificationResponse publishAvailabilityUpdate(AvailabilityPublishedEvent event) {
		try (NotificationPublishLockManager.PublishLock publishLock =
				notificationPublishLockManager.acquire(event.doctorId(), PUBLISH_LOCK_TIMEOUT)) {
			if (!publishLock.isAcquired()) {
				throw new ResponseStatusException(HttpStatus.CONFLICT,
						"Another availability notification publish is already running for this doctor");
			}
			List<PatientSubscription> subscriptions = patientSubscriptionRepository
					.findActiveForAvailabilityDate(event.availableDate());
			List<NotificationLog> notifications = new ArrayList<>();
			for (PatientSubscription subscription : subscriptions) {
				if (matchesSubscription(subscription, event)) {
					notifications.add(buildNotification(subscription, event));
				}
			}
			int created = deliverConcurrently(notifications);
			return new PublishNotificationResponse(subscriptions.size(), created);
		}
		catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
					"Notification publish was interrupted. Please try again.", exception);
		}
	}

	@Override
	public Page<NotificationLog> findNotificationsByPatient(Long patientId, String notificationType,
			String notificationStatus, LocalDate fromDate, LocalDate toDate, Boolean unread, Pageable pageable) {
		if (patientId == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "patientId is required");
		}
		String typeFilter = normalize(notificationType);
		String statusFilter = normalize(notificationStatus);
		if (Boolean.TRUE.equals(unread)) {
			return notificationLogRepository.findByPatientIdAndReadAtIsNull(patientId, pageable);
		}
		if (fromDate != null || toDate != null) {
			LocalDateTime start = (fromDate != null ? fromDate : LocalDate.of(1970, 1, 1)).atStartOfDay();
			LocalDateTime end = (toDate != null ? toDate : LocalDate.of(2999, 12, 31)).atTime(LocalTime.MAX);
			Page<NotificationLog> datePage = notificationLogRepository.findByPatientIdAndSentAtBetween(patientId, start,
					end, pageable);
			if (typeFilter == null && statusFilter == null) {
				return datePage;
			}
			List<NotificationLog> filtered = datePage.getContent().stream()
					.filter(log -> matchesEqualsIgnoreCase(log.getNotificationType(), typeFilter))
					.filter(log -> matchesEqualsIgnoreCase(log.getNotificationStatus(), statusFilter)).toList();
			return new PageImpl<>(filtered, pageable, filtered.size());
		}
		if (typeFilter != null && statusFilter != null) {
			return notificationLogRepository.findByPatientIdAndNotificationTypeIgnoreCaseAndNotificationStatusIgnoreCase(
					patientId, typeFilter, statusFilter, pageable);
		}
		if (typeFilter != null) {
			return notificationLogRepository.findByPatientIdAndNotificationTypeIgnoreCase(patientId, typeFilter,
					pageable);
		}
		if (statusFilter != null) {
			return notificationLogRepository.findByPatientIdAndNotificationStatusIgnoreCase(patientId, statusFilter,
					pageable);
		}
		return notificationLogRepository.findByPatientId(patientId, pageable);
	}

	@Override
	public NotificationLog markNotificationAsRead(Long id) {
		NotificationLog log = notificationLogRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
						"Notification not found with id: " + id));
		if (log.getReadAt() == null) {
			log.setReadAt(LocalDateTime.now());
			return notificationLogRepository.save(log);
		}
		return log;
	}

	@Override
	public long countUnread(Long patientId) {
		if (patientId == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "patientId is required");
		}
		return notificationLogRepository.countByPatientIdAndReadAtIsNull(patientId);
	}

	private int deliverConcurrently(List<NotificationLog> notifications) {
		Map<String, String> parentMdc = MDC.getCopyOfContextMap();
		List<CompletableFuture<Boolean>> futures = notifications.stream()
				.map(notification -> CompletableFuture.supplyAsync(
						() -> deliverAndSave(notification, parentMdc), notificationExecutorService))
				.toList();
		int created = 0;
		for (CompletableFuture<Boolean> future : futures) {
			try {
				if (Boolean.TRUE.equals(future.join())) {
					created++;
				}
			}
			catch (CompletionException exception) {
				log.warn("Notification worker failed", exception.getCause() != null ? exception.getCause() : exception);
			}
		}
		return created;
	}

	private boolean deliverAndSave(NotificationLog notification, Map<String, String> parentMdc) {
		Map<String, String> previousMdc = MDC.getCopyOfContextMap();
		try {
			if (parentMdc != null) {
				MDC.setContextMap(parentMdc);
			}
			else {
				MDC.clear();
			}
			notificationLogRepository.save(notificationDeliveryService.deliver(notification));
			return true;
		}
		catch (RuntimeException exception) {
			log.warn("Could not deliver notification for patientId={} doctorId={}",
					notification.getPatientId(), notification.getDoctorId(), exception);
			return false;
		}
		finally {
			if (previousMdc != null) {
				MDC.setContextMap(previousMdc);
			}
			else {
				MDC.clear();
			}
		}
	}

	private NotificationLog buildNotification(PatientSubscription subscription, AvailabilityPublishedEvent event) {
		NotificationLog log = new NotificationLog();
		log.setPatientId(subscription.getPatientId());
		log.setNotificationType("APP");
		log.setNotificationStatus("SENT");
		log.setMessage(buildMessage(event));
		log.setDoctorId(event.doctorId());
		log.setDoctorName(firstNonBlank(event.doctorName(), subscription.getDoctorName()));
		log.setHospitalName(firstNonBlank(event.hospitalName(), subscription.getHospitalName()));
		log.setSpecilazation(firstNonBlank(event.specilazation(), subscription.getSpecilazation()));
		log.setCity(firstNonBlank(event.city(), subscription.getCity()));
		log.setAvailableDate(event.availableDate());
		log.setSentAt(LocalDateTime.now());
		return log;
	}

	private String buildMessage(AvailabilityPublishedEvent event) {
		String doctorName = firstNonBlank(event.doctorName(), "Your doctor");
		String status = firstNonBlank(event.availabilityStatus(), "available");
		StringBuilder message = new StringBuilder();
		message.append(doctorName).append(" updated availability for ").append(event.availableDate()).append(": ")
				.append(status);
		if (event.startTime() != null && event.endTime() != null) {
			message.append(" from ").append(event.startTime()).append(" to ").append(event.endTime());
		}
		if (event.patientMessage() != null && !event.patientMessage().isBlank()) {
			message.append(". Message: ").append(event.patientMessage().trim());
		}
		return message.toString();
	}

	private boolean matchesSubscription(PatientSubscription subscription, AvailabilityPublishedEvent event) {
		if (subscription.getDoctorId() != null && !subscription.getDoctorId().equals(event.doctorId())) {
			return false;
		}
		if (!matchesText(subscription.getDoctorName(), event.doctorName())) {
			return false;
		}
		if (!matchesText(subscription.getHospitalName(), event.hospitalName())) {
			return false;
		}
		if (!matchesText(subscription.getSpecilazation(), event.specilazation())) {
			return false;
		}
		return matchesText(subscription.getCity(), event.city());
	}

	private boolean matchesText(String expectedValue, String actualValue) {
		if (expectedValue == null || expectedValue.isBlank()) {
			return true;
		}
		return actualValue != null && expectedValue.trim().equalsIgnoreCase(actualValue.trim());
	}

	private boolean matchesEqualsIgnoreCase(String actual, String expected) {
		if (expected == null) {
			return true;
		}
		return actual != null && actual.equalsIgnoreCase(expected);
	}

	private String normalize(String value) {
		return value == null || value.isBlank() ? null : value.trim();
	}

	private String firstNonBlank(String first, String second) {
		if (first != null && !first.isBlank()) {
			return first;
		}
		return second;
	}
}
