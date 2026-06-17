package com.doctoravailability.availability.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.doctoravailability.availability.client.NotificationServiceClient.AvailabilityPublishedEvent;
import com.doctoravailability.availability.client.NotificationServiceClient.PublishNotificationResponse;

@Component
public class NotificationServiceClientFallback implements NotificationServiceClient {

	private static final Logger log = LoggerFactory.getLogger(NotificationServiceClientFallback.class);

	@Override
	public PublishNotificationResponse publishAvailabilityUpdate(String requestId, AvailabilityPublishedEvent event) {
		log.warn("notification-service unavailable; availability update saved but patient notifications were skipped");
		return new PublishNotificationResponse(0, 0);
	}
}
