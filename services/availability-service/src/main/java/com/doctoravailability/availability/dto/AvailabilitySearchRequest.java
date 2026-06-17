package com.doctoravailability.availability.dto;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record AvailabilitySearchRequest(
		@NotEmpty(message = "doctorIds are required")
		List<Long> doctorIds,
		@NotNull(message = "availableDate is required")
		LocalDate availableDate) {
}
