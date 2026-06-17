package com.doctoravailability.admin.dto;

import java.time.LocalDate;

public record AdminDashboardStatsDto(
		LocalDate summaryDate,
		long totalUsers,
		long doctorsCount,
		long patientsCount,
		long adminsCount,
		long enabledUsers,
		long disabledUsers,
		long pendingDoctorVerifications,
		long approvedDoctorVerifications,
		long rejectedDoctorVerifications,
		long totalAvailabilityEntries,
		long todayAvailabilityEntries,
		long todayAvailableEntries,
		long todayUnavailableEntries,
		long weeklyScheduleEntries,
		long totalNotifications,
		long sentNotifications,
		long unreadNotifications,
		long todayNotifications,
		long subscriptions,
		long activeSubscriptions) {
}
