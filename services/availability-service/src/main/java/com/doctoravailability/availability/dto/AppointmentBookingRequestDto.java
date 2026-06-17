package com.doctoravailability.availability.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AppointmentBookingRequestDto(
		@NotNull Long patientId,
		@Size(max = 100) String patientName,
		@NotNull Long doctorId,
		@NotNull @FutureOrPresent LocalDate appointmentDate,
		@NotNull LocalTime startTime,
		@NotNull LocalTime endTime,
		@Size(max = 255) String patientMessage) {
}
