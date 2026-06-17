package com.doctoravailability.notification.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record NotificationLogResponseDto(
		Long id,
		Long patientId,
		String patientName,
		String notificationType,
		String notificationStatus,
		String recipientAddress,
		String deliveryChannels,
		String deliveryStatus,
		String deliveryError,
		String message,
		Long doctorId,
		String doctorName,
		String hospitalName,
		String specilazation,
		String city,
		LocalDate availableDate,
		LocalDateTime sentAt,
		LocalDateTime deliveredAt,
		LocalDateTime readAt,
		boolean unread) {
}
