package com.doctoravailability.notification;

import com.doctoravailability.notification.dto.NotificationLogResponseDto;
import com.doctoravailability.notification.dto.PatientSubscriptionResponseDto;
import com.doctoravailability.notification.model.NotificationLog;
import com.doctoravailability.notification.model.PatientSubscription;

public final class NotificationApiMapper {

	private NotificationApiMapper() {
	}

	public static PatientSubscriptionResponseDto toResponse(PatientSubscription subscription) {
		return new PatientSubscriptionResponseDto(subscription.getId(), subscription.getPatientId(),
				subscription.getDoctorId(), subscription.getDoctorName(), subscription.getHospitalName(),
				subscription.getSpecilazation(), subscription.getCity(), subscription.getRequiredDate(),
				subscription.isActive());
	}

	public static NotificationLogResponseDto toResponse(NotificationLog log) {
		return new NotificationLogResponseDto(log.getId(), log.getPatientId(), log.getPatientName(),
				log.getNotificationType(), log.getNotificationStatus(), log.getRecipientAddress(),
				log.getDeliveryChannels(), log.getDeliveryStatus(), log.getDeliveryError(), log.getMessage(),
				log.getDoctorId(), log.getDoctorName(), log.getHospitalName(), log.getSpecilazation(),
				log.getCity(), log.getAvailableDate(), log.getSentAt(), log.getDeliveredAt(), log.getReadAt(),
				log.getReadAt() == null);
	}
}
