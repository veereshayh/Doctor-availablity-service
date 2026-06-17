package com.doctoravailability.notification.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.doctoravailability.notification.client.PatientContactDto;
import com.doctoravailability.notification.client.ResilientPatientContactClient;
import com.doctoravailability.notification.config.NotificationDeliveryProperties;
import com.doctoravailability.notification.model.NotificationLog;

@Service
public class NotificationDeliveryServiceImpl implements NotificationDeliveryService {

	private static final Logger log = LoggerFactory.getLogger(NotificationDeliveryServiceImpl.class);

	private final NotificationDeliveryProperties properties;
	private final ResilientPatientContactClient patientContactClient;
	private final RestClient restClient;

	public NotificationDeliveryServiceImpl(NotificationDeliveryProperties properties,
			ResilientPatientContactClient patientContactClient, RestClient.Builder restClientBuilder) {
		this.properties = properties;
		this.patientContactClient = patientContactClient;
		this.restClient = restClientBuilder.build();
	}

	@Override
	public NotificationLog deliver(NotificationLog notificationLog) {
		List<String> deliveredChannels = new ArrayList<>();
		List<String> failedChannels = new ArrayList<>();
		PatientContactDto contact = null;

		if (properties.getApp().isEnabled()) {
			deliveredChannels.add("APP");
		}

		if (properties.getEmail().isEnabled() || properties.getSms().isEnabled() || properties.getPush().isEnabled()) {
			contact = findPatientContact(notificationLog);
		}

		if (properties.getEmail().isEnabled()) {
			deliverEmail(notificationLog, contact, deliveredChannels, failedChannels);
		}
		if (properties.getSms().isEnabled()) {
			deliverSms(notificationLog, contact, deliveredChannels, failedChannels);
		}
		if (properties.getPush().isEnabled()) {
			deliverPush(notificationLog, contact, deliveredChannels, failedChannels);
		}

		notificationLog.setDeliveryChannels(String.join(",", deliveredChannels));
		notificationLog.setDeliveryStatus(resolveDeliveryStatus(deliveredChannels, failedChannels));
		notificationLog.setDeliveryError(failedChannels.isEmpty() ? null : String.join("; ", failedChannels));
		notificationLog.setDeliveredAt(deliveredChannels.isEmpty() ? null : LocalDateTime.now());
		return notificationLog;
	}

	private PatientContactDto findPatientContact(NotificationLog notificationLog) {
		try {
			PatientContactDto contact = patientContactClient.findPatientById(notificationLog.getPatientId());
			if (contact != null) {
				notificationLog.setPatientName(contact.patientName());
			}
			return contact;
		}
		catch (RuntimeException ex) {
			log.warn("Could not fetch patient contact for patientId={}", notificationLog.getPatientId(), ex);
			return null;
		}
	}

	private void deliverEmail(NotificationLog notificationLog, PatientContactDto contact, List<String> deliveredChannels,
			List<String> failedChannels) {
		if (!canUseChannel(contact, "EMAIL")) {
			failedChannels.add("EMAIL skipped because patient email notifications are disabled or missing");
			return;
		}
		try {
			if (isWebhook(properties.getEmail().getProvider())) {
				postWebhook(properties.getEmail().getWebhookUrl(), "EMAIL", notificationLog, contact.email());
			}
			else {
				log.info("Email provider is LOG. Would send email to patientId={} email={}",
						notificationLog.getPatientId(), contact.email());
			}
			notificationLog.setRecipientAddress(contact.email());
			deliveredChannels.add("EMAIL");
		}
		catch (RuntimeException ex) {
			failedChannels.add("EMAIL failed: " + ex.getMessage());
			log.warn("Email notification failed for patientId={}", notificationLog.getPatientId(), ex);
		}
	}

	private void deliverSms(NotificationLog notificationLog, PatientContactDto contact, List<String> deliveredChannels,
			List<String> failedChannels) {
		if (!canUseChannel(contact, "SMS")) {
			failedChannels.add("SMS skipped because patient mobile notifications are disabled or missing");
			return;
		}
		try {
			if (isWebhook(properties.getSms().getProvider())) {
				postWebhook(properties.getSms().getWebhookUrl(), "SMS", notificationLog, contact.mobileNumber());
			}
			else {
				log.info("SMS provider is LOG. Would send SMS to patientId={} mobile={}",
						notificationLog.getPatientId(), contact.mobileNumber());
			}
			deliveredChannels.add("SMS");
		}
		catch (RuntimeException ex) {
			failedChannels.add("SMS failed: " + ex.getMessage());
			log.warn("SMS notification failed for patientId={}", notificationLog.getPatientId(), ex);
		}
	}

	private void deliverPush(NotificationLog notificationLog, PatientContactDto contact, List<String> deliveredChannels,
			List<String> failedChannels) {
		if (contact == null || !contact.notificationEnabled()) {
			failedChannels.add("PUSH skipped because patient notifications are disabled or contact is missing");
			return;
		}
		try {
			if (isWebhook(properties.getPush().getProvider())) {
				postWebhook(properties.getPush().getWebhookUrl(), "PUSH", notificationLog,
						String.valueOf(notificationLog.getPatientId()));
			}
			else {
				log.info("Push provider is LOG. Would send push notification to patientId={}",
						notificationLog.getPatientId());
			}
			deliveredChannels.add("PUSH");
		}
		catch (RuntimeException ex) {
			failedChannels.add("PUSH failed: " + ex.getMessage());
			log.warn("Push notification failed for patientId={}", notificationLog.getPatientId(), ex);
		}
	}

	private boolean canUseChannel(PatientContactDto contact, String channel) {
		if (contact == null || !contact.notificationEnabled()) {
			return false;
		}
		String preference = contact.preferredNotificationType();
		boolean preferenceMatches = preference == null || preference.isBlank() || "ALL".equalsIgnoreCase(preference)
				|| channel.equalsIgnoreCase(preference);
		if (!preferenceMatches) {
			return false;
		}
		if ("EMAIL".equals(channel)) {
			return contact.email() != null && !contact.email().isBlank();
		}
		if ("SMS".equals(channel)) {
			return contact.mobileNumber() != null && !contact.mobileNumber().isBlank();
		}
		return true;
	}

	private boolean isWebhook(String provider) {
		return provider != null && provider.equalsIgnoreCase("webhook");
	}

	private void postWebhook(String webhookUrl, String channel, NotificationLog notificationLog, String recipient) {
		if (webhookUrl == null || webhookUrl.isBlank()) {
			throw new IllegalStateException(channel + " webhook URL is not configured");
		}
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("channel", channel);
		body.put("recipient", recipient);
		body.put("subject", "Doctor availability update");
		body.put("message", notificationLog.getMessage());
		body.put("patientId", notificationLog.getPatientId());
		body.put("doctorId", notificationLog.getDoctorId());
		body.put("doctorName", notificationLog.getDoctorName());
		body.put("availableDate", notificationLog.getAvailableDate());
		restClient.post()
				.uri(webhookUrl)
				.body(body)
				.retrieve()
				.toBodilessEntity();
	}

	private String resolveDeliveryStatus(List<String> deliveredChannels, List<String> failedChannels) {
		if (deliveredChannels.isEmpty()) {
			return "FAILED";
		}
		if (!failedChannels.isEmpty()) {
			return "PARTIAL";
		}
		return "SENT";
	}
}
