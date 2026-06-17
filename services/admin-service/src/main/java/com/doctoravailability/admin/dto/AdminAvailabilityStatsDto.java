package com.doctoravailability.admin.dto;

import java.time.LocalDate;

public record AdminAvailabilityStatsDto(
		LocalDate summaryDate,
		long totalAvailabilityEntries,
		long todayAvailabilityEntries,
		long todayAvailableEntries,
		long todayUnavailableEntries,
		long weeklyScheduleEntries) {

	public static AdminAvailabilityStatsDto empty(LocalDate summaryDate) {
		return new AdminAvailabilityStatsDto(summaryDate, 0, 0, 0, 0, 0);
	}
}
