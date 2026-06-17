package com.doctoravailability.auth.client;

public record PatientProfileRequest(
	String patientName,
	String mobileNumber,
	String email,
	String city,
	String preferredNotificationType,
	boolean notificationEnabled
) {
}
