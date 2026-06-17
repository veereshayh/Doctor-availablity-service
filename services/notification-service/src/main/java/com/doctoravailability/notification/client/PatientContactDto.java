package com.doctoravailability.notification.client;

public record PatientContactDto(
		Long id,
		String patientName,
		String mobileNumber,
		String email,
		String city,
		String preferredNotificationType,
		boolean notificationEnabled) {
}
