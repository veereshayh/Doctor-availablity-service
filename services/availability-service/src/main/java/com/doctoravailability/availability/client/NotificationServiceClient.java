package com.doctoravailability.availability.client;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.doctoravailability.availability.RequestCorrelationFilter;

import jakarta.validation.Valid;

@FeignClient(name = "notification-service", url = "${services.notification.url:}",
		fallback = NotificationServiceClientFallback.class)
public interface NotificationServiceClient {

	record AvailabilityPublishedEvent(
			Long doctorId,
			String doctorName,
			String specilazation,
			String hospitalName,
			String city,
			LocalDate availableDate,
			LocalTime startTime,
			LocalTime endTime,
			String availabilityStatus,
			String patientMessage) {
	}

	record PublishNotificationResponse(int matchedSubscriptions, int createdNotifications) {
	}

	@PostMapping("/notifications/availability")
	PublishNotificationResponse publishAvailabilityUpdate(
			@RequestHeader(RequestCorrelationFilter.REQUEST_ID_HEADER) String requestId,
			@Valid @RequestBody AvailabilityPublishedEvent event);
}
