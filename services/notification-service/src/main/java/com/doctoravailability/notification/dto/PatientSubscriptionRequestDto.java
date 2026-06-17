package com.doctoravailability.notification.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PatientSubscriptionRequestDto(
		@NotNull(message = "patientId is required") Long patientId,
		Long doctorId,
		@Size(max = 100, message = "doctorName must not exceed 100 characters") String doctorName,
		@Size(max = 100, message = "hospitalName must not exceed 100 characters") String hospitalName,
		@Size(max = 100, message = "specilazation must not exceed 100 characters") String specilazation,
		@Size(max = 100, message = "city must not exceed 100 characters") String city,
		LocalDate requiredDate,
		Boolean active) {
}
