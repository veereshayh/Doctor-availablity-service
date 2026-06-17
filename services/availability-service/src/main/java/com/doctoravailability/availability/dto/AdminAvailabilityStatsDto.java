package com.doctoravailability.availability.dto;

import java.time.LocalDate;

public record AdminAvailabilityStatsDto(
		LocalDate summaryDate,
		long totalAvailabilityEntries,
		long todayAvailabilityEntries,
		long todayAvailableEntries,
		long todayUnavailableEntries,
		long weeklyScheduleEntries) {
}
