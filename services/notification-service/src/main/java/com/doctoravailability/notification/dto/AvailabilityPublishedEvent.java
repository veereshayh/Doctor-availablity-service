package com.doctoravailability.notification.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.NotNull;

public record AvailabilityPublishedEvent(
		@NotNull(message = "doctorId is required") Long doctorId,
		String doctorName,
		String specilazation,
		String hospitalName,
		String city,
		@NotNull(message = "availableDate is required") LocalDate availableDate,
		LocalTime startTime,
		LocalTime endTime,
		String availabilityStatus,
		String patientMessage) {
}
