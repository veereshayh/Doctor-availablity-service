package com.doctoravailability.notification.dto;

import java.time.LocalDate;

public record AdminNotificationStatsDto(
		LocalDate summaryDate,
		long totalNotifications,
		long sentNotifications,
		long unreadNotifications,
		long todayNotifications,
		long subscriptions,
		long activeSubscriptions) {
}
