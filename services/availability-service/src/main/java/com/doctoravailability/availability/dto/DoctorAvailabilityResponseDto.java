package com.doctoravailability.availability.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record DoctorAvailabilityResponseDto(
		Long id,
		Long doctorId,
		String doctorName,
		String specilazation,
		String hospitalName,
		String hospitalAddress,
		String city,
		String doctorPhotoUrl,
		LocalDate availableDate,
		LocalTime startTime,
		LocalTime endTime,
		String availabilityStatus,
		String patientMessage,
		LocalDateTime lastUpdatedTime,
		String updatedBy) {
}
