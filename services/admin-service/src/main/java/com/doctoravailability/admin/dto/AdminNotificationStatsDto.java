package com.doctoravailability.admin.dto;

import java.time.LocalDate;

public record AdminNotificationStatsDto(
		LocalDate summaryDate,
		long totalNotifications,
		long sentNotifications,
		long unreadNotifications,
		long todayNotifications,
		long subscriptions,
		long activeSubscriptions) {

	public static AdminNotificationStatsDto empty(LocalDate summaryDate) {
		return new AdminNotificationStatsDto(summaryDate, 0, 0, 0, 0, 0, 0);
	}
}
