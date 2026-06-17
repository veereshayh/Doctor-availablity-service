package com.doctoravailability.patient.client;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public final class AvailabilityServiceDtos {

	private AvailabilityServiceDtos() {
	}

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

	public record AvailabilitySearchRequest(List<Long> doctorIds, LocalDate availableDate) {
	}
}
