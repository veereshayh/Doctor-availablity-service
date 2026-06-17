package com.doctoravailability.availability.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record AppointmentResponseDto(
		Long id,
		Long patientId,
		String patientName,
		Long doctorId,
		LocalDate appointmentDate,
		LocalTime startTime,
		LocalTime endTime,
		String appointmentStatus,
		String patientMessage,
		LocalDateTime createdAt) {
}
