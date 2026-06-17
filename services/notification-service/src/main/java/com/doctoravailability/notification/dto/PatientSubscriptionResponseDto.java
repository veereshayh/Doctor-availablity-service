package com.doctoravailability.notification.dto;

import java.time.LocalDate;

public record PatientSubscriptionResponseDto(
		Long id,
		Long patientId,
		Long doctorId,
		String doctorName,
		String hospitalName,
		String specilazation,
		String city,
		LocalDate requiredDate,
		boolean active) {
}
