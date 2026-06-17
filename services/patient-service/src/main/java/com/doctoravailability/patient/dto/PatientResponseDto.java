package com.doctoravailability.patient.dto;

public record PatientResponseDto(
	Long id,
	String patientName,
	String mobileNumber,
	String email,
	String city,
	String preferredNotificationType,
	boolean notificationEnabled
) {
}
