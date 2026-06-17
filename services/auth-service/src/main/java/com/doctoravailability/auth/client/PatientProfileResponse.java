package com.doctoravailability.auth.client;

public record PatientProfileResponse(
	Long id,
	String patientName,
	String mobileNumber,
	String email,
	String city,
	String preferredNotificationType,
	boolean notificationEnabled
) {
}
