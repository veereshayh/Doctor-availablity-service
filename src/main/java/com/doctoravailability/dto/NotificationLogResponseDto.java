package com.doctoravailability.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationLogResponseDto {

	private Long id;
	private Long patientId;
	private String patientName;
	private String notificationType;
	private String notificationStatus;
	private String recipientAddress;
	private String message;
	private Long doctorId;
	private String hospitalName;
	private String specilazation;
	private String city;
	private LocalDate availableDate;
	private LocalDateTime sentAt;
	private LocalDateTime readAt;
	private boolean unread;
}
