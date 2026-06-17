package com.doctoravailability.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {

	private Long notificationId;
	private String notificationType;
	private String notificationStatus;
	private String recipientAddress;
	private String message;
	private PatientSearchResponse searchResponse;
}
