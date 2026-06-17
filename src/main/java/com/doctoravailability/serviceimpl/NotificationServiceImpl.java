package com.doctoravailability.serviceimpl;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.doctoravailability.dto.DoctorRecommendationDto;
import com.doctoravailability.dto.NotificationRequest;
import com.doctoravailability.dto.NotificationResponse;
import com.doctoravailability.dto.PatientSearchResponse;
import com.doctoravailability.dto.DoctorAvailabilityResponseDto;
import com.doctoravailability.model.DoctorAvailability;
import com.doctoravailability.model.NotificationLog;
import com.doctoravailability.model.Patient;
import com.doctoravailability.model.PatientSubscription;
import com.doctoravailability.repo.DoctorRepository;
import com.doctoravailability.repo.NotificationLogRepository;
import com.doctoravailability.repo.PatientRepository;
import com.doctoravailability.repo.PatientSubscriptionRepository;
import com.doctoravailability.security.OwnershipAuthorizationService;
import com.doctoravailability.service.NotificationService;
import com.doctoravailability.service.PatientSearchService;

@Service
public class NotificationServiceImpl implements NotificationService {

	@Autowired
	private PatientRepository patientRepository;

	@Autowired
	private PatientSearchService patientSearchService;

	@Autowired
	private NotificationLogRepository notificationLogRepository;

	@Autowired
	private PatientSubscriptionRepository patientSubscriptionRepository;

	@Autowired
	private DoctorRepository doctorRepository;

	@Autowired
	private OwnershipAuthorizationService ownershipAuthorizationService;

	@Override
	public NotificationResponse sendAvailabilityNotification(NotificationRequest notificationRequest) {
		return sendAvailabilityNotificationInternal(notificationRequest, true);
	}

	@Override
	public void sendAutomaticNotificationsForAvailability(DoctorAvailability doctorAvailability) {
		List<PatientSubscription> subscriptions = patientSubscriptionRepository
				.findActiveSubscriptionsForAvailabilityDate(doctorAvailability.getAvailableDate());
		for (PatientSubscription subscription : subscriptions) {
			if (!matchesSubscription(subscription, doctorAvailability)) {
				continue;
			}

			NotificationRequest notificationRequest = new NotificationRequest(subscription.getPatientId(),
					subscription.getDoctorId(), firstNonBlank(subscription.getHospitalName(),
							doctorAvailability.getHospitalName()),
					firstNonBlank(subscription.getSpecilazation(), doctorAvailability.getSpecilazation()),
					firstNonBlank(subscription.getCity(), resolveDoctorCity(doctorAvailability.getDoctorId())),
					doctorAvailability.getAvailableDate());
			sendAvailabilityNotificationInternal(notificationRequest, false);
		}
	}

	@Override
	public Page<NotificationLog> findAllNotifications(String notificationType, String notificationStatus,
			java.time.LocalDate fromDate, java.time.LocalDate toDate, Pageable pageable) {
		Long currentPatientId = ownershipAuthorizationService.requireCurrentUserPatientId();
		return findByFilters(currentPatientId, notificationType, notificationStatus, fromDate, toDate, pageable);
	}

	@Override
	public Page<NotificationLog> findNotificationsByPatientId(Long patientId, String notificationType,
			String notificationStatus, java.time.LocalDate fromDate, java.time.LocalDate toDate, Pageable pageable) {
		ownershipAuthorizationService.requirePatientOwnership(patientId);
		return findByFilters(patientId, notificationType, notificationStatus, fromDate, toDate, pageable);
	}

	@Override
	public NotificationLog markNotificationAsRead(Long id) {
		NotificationLog notificationLog = notificationLogRepository.findNotificationLogById(id);
		if (notificationLog == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification not found with id: " + id);
		}
		ownershipAuthorizationService.requirePatientOwnership(notificationLog.getPatientId());
		if (notificationLog.getReadAt() == null) {
			notificationLog.setReadAt(LocalDateTime.now());
			return notificationLogRepository.save(notificationLog);
		}
		return notificationLog;
	}

	private NotificationResponse sendAvailabilityNotificationInternal(NotificationRequest notificationRequest,
			boolean enforceOwnership) {
		if (notificationRequest.getPatientId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "patientId is required");
		}
		if (enforceOwnership) {
			ownershipAuthorizationService.requirePatientOwnership(notificationRequest.getPatientId());
		}

		Patient patient = patientRepository.findPatientById(notificationRequest.getPatientId());
		if (patient == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND,
					"Patient not found with id: " + notificationRequest.getPatientId());
		}

		PatientSearchResponse searchResponse = patientSearchService.searchDoctorAvailability(
				notificationRequest.getDoctorId(), notificationRequest.getHospitalName(),
				notificationRequest.getSpecilazation(), notificationRequest.getCity(),
				notificationRequest.getAvailableDate());

		String notificationType = resolveNotificationType(patient);
		String recipientAddress = resolveRecipientAddress(patient, notificationType);
		String notificationStatus = patient.isNotificationEnabled() ? "SENT" : "SKIPPED";
		String message = buildNotificationMessage(patient, searchResponse, notificationRequest.getAvailableDate());
		ResolvedNotificationContext resolvedContext = resolveNotificationContext(notificationRequest, searchResponse);

		NotificationLog notificationLog = new NotificationLog();
		notificationLog.setPatientId(patient.getId());
		notificationLog.setPatientName(patient.getPatientName());
		notificationLog.setNotificationType(notificationType);
		notificationLog.setNotificationStatus(notificationStatus);
		notificationLog.setRecipientAddress(recipientAddress);
		notificationLog.setMessage(message);
		notificationLog.setDoctorId(resolvedContext.doctorId());
		notificationLog.setHospitalName(resolvedContext.hospitalName());
		notificationLog.setSpecilazation(resolvedContext.specilazation());
		notificationLog.setCity(resolvedContext.city());
		notificationLog.setAvailableDate(notificationRequest.getAvailableDate());
		notificationLog.setSentAt(LocalDateTime.now());

		NotificationLog savedNotification = notificationLogRepository.save(notificationLog);

		return new NotificationResponse(savedNotification.getId(), notificationType, notificationStatus,
				recipientAddress, message, searchResponse);
	}

	private String resolveNotificationType(Patient patient) {
		if (patient.getPreferredNotificationType() == null || patient.getPreferredNotificationType().isBlank()) {
			return "SMS";
		}
		return patient.getPreferredNotificationType().toUpperCase();
	}

	private String resolveRecipientAddress(Patient patient, String notificationType) {
		return switch (notificationType) {
		case "EMAIL" -> patient.getEmail();
		case "PUSH" -> "APP_USER_" + patient.getId();
		default -> patient.getMobileNumber();
		};
	}

	private String buildNotificationMessage(Patient patient, PatientSearchResponse searchResponse,
			java.time.LocalDate availableDate) {
		StringBuilder messageBuilder = new StringBuilder();
		messageBuilder.append("Hello ").append(patient.getPatientName()).append(", ");
		messageBuilder.append(searchResponse.getMessage());

		if (searchResponse.getRequestedDoctorAvailability() != null) {
			messageBuilder.append(" Visiting time: ")
					.append(searchResponse.getRequestedDoctorAvailability().getStartTime())
					.append(" to ")
					.append(searchResponse.getRequestedDoctorAvailability().getEndTime())
					.append(".");
			if (searchResponse.getRequestedDoctorAvailability().getPatientMessage() != null
					&& !searchResponse.getRequestedDoctorAvailability().getPatientMessage().isBlank()) {
				messageBuilder.append(" Message from doctor: ")
						.append(searchResponse.getRequestedDoctorAvailability().getPatientMessage())
						.append(".");
			}
		}

		if (searchResponse.getRecommendations() != null && !searchResponse.getRecommendations().isEmpty()) {
			String recommendationText = searchResponse.getRecommendations().stream().limit(3)
					.map(this::formatRecommendation).collect(Collectors.joining("; "));
			messageBuilder.append(" Other available doctors for ").append(availableDate).append(": ")
					.append(recommendationText).append(".");
		} else if (!searchResponse.isAvailable()) {
			messageBuilder.append(" No alternate doctor is available for this search right now. Please contact the hospital desk.");
		}

		return messageBuilder.toString();
	}

	private String formatRecommendation(DoctorRecommendationDto recommendation) {
		return recommendation.getDoctorName() + " - " + recommendation.getSpecilazation() + " at "
				+ recommendation.getHospitalName() + ", " + recommendation.getCity() + ", "
				+ recommendation.getStartTime() + "-"
				+ recommendation.getEndTime()
				+ (recommendation.getPatientMessage() != null && !recommendation.getPatientMessage().isBlank()
						? ", doctor message: " + recommendation.getPatientMessage()
						: "")
				+ "";
	}

	private boolean matchesSubscription(PatientSubscription subscription, DoctorAvailability doctorAvailability) {
		if (subscription.getDoctorId() != null && !subscription.getDoctorId().equals(doctorAvailability.getDoctorId())) {
			return false;
		}
		if (!matchesText(subscription.getHospitalName(), doctorAvailability.getHospitalName())) {
			return false;
		}
		if (!matchesText(subscription.getSpecilazation(), doctorAvailability.getSpecilazation())) {
			return false;
		}
		return matchesText(subscription.getCity(), resolveDoctorCity(doctorAvailability.getDoctorId()));
	}

	private boolean matchesText(String expectedValue, String actualValue) {
		if (expectedValue == null || expectedValue.isBlank()) {
			return true;
		}
		if (actualValue == null) {
			return false;
		}
		return expectedValue.trim().equalsIgnoreCase(actualValue.trim());
	}

	private String firstNonBlank(String firstValue, String secondValue) {
		if (firstValue != null && !firstValue.isBlank()) {
			return firstValue;
		}
		return secondValue;
	}

	private String resolveDoctorCity(Long doctorId) {
		if (doctorId == null) {
			return null;
		}
		var doctor = doctorRepository.findDoctorById(doctorId);
		return doctor != null ? doctor.getCity() : null;
	}

	private ResolvedNotificationContext resolveNotificationContext(NotificationRequest notificationRequest,
			PatientSearchResponse searchResponse) {
		Long doctorId = notificationRequest.getDoctorId();
		String hospitalName = notificationRequest.getHospitalName();
		String specilazation = notificationRequest.getSpecilazation();
		String city = notificationRequest.getCity();

		DoctorAvailabilityResponseDto requestedAvailability = searchResponse.getRequestedDoctorAvailability();
		if (requestedAvailability != null) {
			doctorId = requestedAvailability.getDoctorId();
			hospitalName = requestedAvailability.getHospitalName();
			specilazation = requestedAvailability.getSpecilazation();
		}

		if ((hospitalName == null || hospitalName.isBlank() || specilazation == null || specilazation.isBlank()
				|| city == null || city.isBlank()) && searchResponse.getRecommendations() != null
				&& !searchResponse.getRecommendations().isEmpty()) {
			DoctorRecommendationDto recommendation = searchResponse.getRecommendations().get(0);
			if (hospitalName == null || hospitalName.isBlank()) {
				hospitalName = recommendation.getHospitalName();
			}
			if (specilazation == null || specilazation.isBlank()) {
				specilazation = recommendation.getSpecilazation();
			}
			if (city == null || city.isBlank()) {
				city = recommendation.getCity();
			}
		}

		return new ResolvedNotificationContext(doctorId, hospitalName, specilazation, city);
	}

	private record ResolvedNotificationContext(Long doctorId, String hospitalName, String specilazation, String city) {
	}

	private Page<NotificationLog> findByFilters(Long patientId, String notificationType, String notificationStatus,
			java.time.LocalDate fromDate, java.time.LocalDate toDate, Pageable pageable) {
		String typeFilter = normalize(notificationType);
		String statusFilter = normalize(notificationStatus);

		if (fromDate != null || toDate != null) {
			LocalDateTime fromDateTime = (fromDate != null ? fromDate : java.time.LocalDate.of(1970, 1, 1))
					.atStartOfDay();
			LocalDateTime toDateTime = (toDate != null ? toDate : java.time.LocalDate.of(2999, 12, 31))
					.atTime(LocalTime.MAX);
			Page<NotificationLog> datePage = notificationLogRepository.findByPatientIdAndSentAtBetween(patientId,
					fromDateTime, toDateTime, pageable);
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

	private String normalize(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim();
	}

	private boolean matchesEqualsIgnoreCase(String actual, String expected) {
		if (expected == null) {
			return true;
		}
		if (actual == null) {
			return false;
		}
		return actual.equalsIgnoreCase(expected);
	}
}
