package com.doctoravailability.availability.dto;

import java.time.LocalDateTime;
import java.time.LocalTime;

public record DoctorWeeklyScheduleResponseDto(
		Long id,
		Long doctorId,
		String dayOfWeek,
		LocalTime startTime,
		LocalTime endTime,
		boolean active,
		String patientMessage,
		LocalDateTime updatedAt,
		String updatedBy) {
}
